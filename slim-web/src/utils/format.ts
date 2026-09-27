import dayjs from 'dayjs'

/** 格式化为 YYYY-MM-DD */
export function fmtDate(d: string | Date | null | undefined): string {
  if (!d) return ''
  return dayjs(d).format('YYYY-MM-DD')
}

/** 格式化为 YYYY-MM-DD HH:mm */
export function fmtDateTime(d: string | Date | null | undefined): string {
  if (!d) return ''
  return dayjs(d).format('YYYY-MM-DD HH:mm')
}

/** 数字保留 1 位小数 */
export function fmt1(n: number | null | undefined): string {
  if (n === null || n === undefined || isNaN(n)) return '--'
  return Number(n).toFixed(1)
}

/** 数字保留 0 位小数 */
export function fmt0(n: number | null | undefined): string {
  if (n === null || n === undefined || isNaN(n)) return '--'
  return Math.round(Number(n)).toString()
}

/** 计算 BMI：体重kg / 身高m² */
export function calcBmi(weightKg: number | null | undefined, heightCm: number | null | undefined): number | null {
  if (!weightKg || !heightCm) return null
  const m = heightCm / 100
  return weightKg / (m * m)
}

/** 中国成人 BMI 区间判定 */
export function bmiCategory(bmi: number | null): { label: string; type: 'success' | 'warning' | 'danger' | 'info' } {
  if (bmi === null) return { label: '--', type: 'info' }
  if (bmi < 18.5) return { label: '偏瘦', type: 'warning' }
  if (bmi < 24) return { label: '正常', type: 'success' }
  if (bmi < 28) return { label: '超重', type: 'warning' }
  return { label: '肥胖', type: 'danger' }
}
