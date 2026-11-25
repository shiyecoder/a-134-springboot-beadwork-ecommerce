package com.shizhuji.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shizhuji.common.PageResult;
import com.shizhuji.entity.*;
import com.shizhuji.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 订单服务类
 */
@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private AddressMapper addressMapper;

    /**
     * 创建订单
     * @param userId 用户ID
     * @param addressId 收货地址ID
     * @param cartItemIds 购物车项ID列表
     * @param remark 备注
     * @return 创建的订单
     */
    @Transactional
    public Order createOrder(Long userId, Long addressId, List<Long> cartItemIds, String remark) {
        // 1. 获取收货地址
        UserAddress address = addressMapper.findById(addressId);
        if (address == null) {
            throw new RuntimeException("收货地址不存在");
        }

        // 2. 获取购物车项并校验
        List<CartItem> cartItems = new ArrayList<>();
        for (Long id : cartItemIds) {
            CartItem item = cartMapper.findById(id);
            if (item != null && item.getUserId().equals(userId)) {
                cartItems.add(item);
            }
        }
        if (cartItems.isEmpty()) {
            throw new RuntimeException("购物车项为空");
        }

        // 3. 计算金额并构建订单项
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Product product = productMapper.findById(cartItem.getProductId());
            if (product == null) {
                throw new RuntimeException("商品不存在");
            }
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("商品库存不足: " + product.getName());
            }
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getMainImage());
            orderItem.setPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setTotalPrice(itemTotal);
            orderItems.add(orderItem);
        }

        // 4. 创建订单
        Order order = new Order();
        order.setOrderNo("SZJ" + System.currentTimeMillis());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setStatus(0); // 待付款
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        order.setRemark(remark);
        orderMapper.insert(order);

        // 5. 创建订单项
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 6. 扣减库存，增加销量
        for (CartItem cartItem : cartItems) {
            Product product = productMapper.findById(cartItem.getProductId());
            product.setStock(product.getStock() - cartItem.getQuantity());
            product.setSales(product.getSales() + cartItem.getQuantity());
            productMapper.updateById(product);
        }

        // 7. 删除购物车项
        for (Long id : cartItemIds) {
            cartMapper.deleteById(id);
        }

        order.setItems(orderItems);
        return order;
    }

    /**
     * 查询用户订单列表
     */
    public PageResult<Order> findByUserId(Long userId, Integer status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Order> list = orderMapper.findByUserId(userId, status);
        // 附带订单项
        for (Order order : list) {
            order.setItems(orderItemMapper.findByOrderId(order.getId()));
        }
        PageInfo<Order> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize());
    }

    /**
     * 查询订单详情
     */
    public Order getDetail(Long id) {
        Order order = orderMapper.findById(id);
        if (order != null) {
            order.setItems(orderItemMapper.findByOrderId(id));
        }
        return order;
    }

    /**
     * 管理端查询所有订单
     */
    public PageResult<Order> findAll(String orderNo, Integer status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Order> list = orderMapper.findAll(orderNo, status);
        for (Order order : list) {
            order.setItems(orderItemMapper.findByOrderId(order.getId()));
        }
        PageInfo<Order> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize());
    }

    /**
     * 支付订单 (0 -> 1)
     */
    @Transactional
    public void payOrder(Long id, Long userId) {
        Order order = orderMapper.findById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常，无法支付");
        }
        order.setStatus(1);
        order.setPayTime(new Date());
        orderMapper.updateById(order);
    }

    /**
     * 取消订单 (0 -> 4)
     */
    @Transactional
    public void cancelOrder(Long id, Long userId) {
        Order order = orderMapper.findById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常，无法取消");
        }
        order.setStatus(4);
        orderMapper.updateById(order);

        // 恢复库存
        List<OrderItem> items = orderItemMapper.findByOrderId(id);
        for (OrderItem item : items) {
            Product product = productMapper.findById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                product.setSales(product.getSales() - item.getQuantity());
                productMapper.updateById(product);
            }
        }
    }

    /**
     * 发货 (1 -> 2) - 管理端
     */
    @Transactional
    public void shipOrder(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态异常，无法发货");
        }
        order.setStatus(2);
        order.setShipTime(new Date());
        orderMapper.updateById(order);
    }

    /**
     * 确认收货 (2 -> 3)
     */
    @Transactional
    public void receiveOrder(Long id, Long userId) {
        Order order = orderMapper.findById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new RuntimeException("订单状态异常，无法确认收货");
        }
        order.setStatus(3);
        order.setReceiveTime(new Date());
        orderMapper.updateById(order);
    }

    /**
     * 退款 (1 -> 5) - 管理端
     */
    @Transactional
    public void refundOrder(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态异常，无法退款");
        }
        order.setStatus(5);
        orderMapper.updateById(order);

        // 恢复库存
        List<OrderItem> items = orderItemMapper.findByOrderId(id);
        for (OrderItem item : items) {
            Product product = productMapper.findById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                product.setSales(product.getSales() - item.getQuantity());
                productMapper.updateById(product);
            }
        }
    }

    /**
     * 查询最近N条订单
     */
    public List<Order> findRecentOrders(Integer limit) {
        List<Order> orders = orderMapper.findRecentOrders(limit);
        for (Order order : orders) {
            order.setItems(orderItemMapper.findByOrderId(order.getId()));
        }
        return orders;
    }
}