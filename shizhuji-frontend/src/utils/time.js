/**
 * 时间格式化工具
 * 提供全局时间格式化函数，支持多种格式
 */

/**
 * 格式化时间
 * @param {string|number|Date} time - 时间值，支持时间戳、日期字符串、Date 对象
 * @param {string} format - 格式模板，默认 'YYYY-MM-DD HH:mm:ss'
 *   支持的占位符：YYYY（年）、MM（月）、DD（日）、HH（时）、mm（分）、ss（秒）
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(time, format = 'YYYY-MM-DD HH:mm:ss') {
  // 处理空值
  if (time === null || time === undefined || time === '') {
    return ''
  }

  // 转换为 Date 对象
  let date
  if (time instanceof Date) {
    date = time
  } else if (typeof time === 'number') {
    // 时间戳（支持秒级和毫秒级）
    date = new Date(time < 1e12 ? time * 1000 : time)
  } else if (typeof time === 'string') {
    // 处理字符串中的 T 和时区信息，兼容 ISO 格式
    date = new Date(time.replace(/-/g, '/').replace('T', ' ').replace(/\.\d+Z?$/, ''))
  } else {
    return ''
  }

  // 检查日期是否有效
  if (isNaN(date.getTime())) {
    return ''
  }

  // 补零函数
  const pad = (num) => String(num).padStart(2, '0')

  // 提取日期各部分
  const year = date.getFullYear()
  const month = pad(date.getMonth() + 1)
  const day = pad(date.getDate())
  const hours = pad(date.getHours())
  const minutes = pad(date.getMinutes())
  const seconds = pad(date.getSeconds())

  // 替换格式模板中的占位符
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 安装时间格式化函数到 Vue 应用
 * 注册为全局属性 $formatTime，可在模板中直接使用
 * @param {import('vue').App} app - Vue 应用实例
 */
export function installTimeFormat(app) {
  app.config.globalProperties.$formatTime = formatTime
}

export default formatTime
