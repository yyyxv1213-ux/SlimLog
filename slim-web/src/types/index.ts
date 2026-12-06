/** 统一响应包 */
export interface Result<T = unknown> {
  code: number
  message: string
  data: T
}

/** 分页结构 */
export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export interface UserInfo {
  id: number
  username: string
  email: string
  nickname: string
  roles: string[]
}

export interface TokenResponse {
  accessToken: string
  refreshToken: string
  expiresIn: number
  userInfo: UserInfo
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  email: string
  password: string
  confirmPassword: string
  nickname?: string
}

export interface ProfileVO {
  userId: number
  gender: string | null
  birthday: string | null
  age: number | null
  heightCm: number | null
  activityLevel: string | null
  goalType: string | null
  targetWeight: number | null
  targetDeadline: string | null
  waterGoalMl: number
  remindEnabled: number
  remindIntervalMin: number
  completed: boolean
}

export interface ProfileRequest {
  gender: string
  birthday: string
  heightCm: number
  activityLevel: string
  goalType?: string
  targetWeight?: number
  targetDeadline?: string
  waterGoalMl?: number
  remindEnabled?: number
  remindIntervalMin?: number
}

/** 身体指标 */
export interface BodyMetricRecord {
  id?: number
  recordDate: string
  weightKg: number
  bodyFatRate?: number | null
  muscleMass?: number | null
  visceralFat?: number | null
  waistCm?: number | null
  note?: string | null
}

export interface MetricVO extends BodyMetricRecord {
  bmi: number | null
  bmiLevel: string | null
}

export interface MetricRequest {
  recordDate?: string
  weightKg: number
  bodyFatRate?: number | null
  muscleMass?: number | null
  visceralFat?: number | null
  waistCm?: number | null
  note?: string | null
}

/** 食物 */
export interface FoodItem {
  id: number
  categoryId: number
  name: string
  namePinyin: string
  calories: number
  protein: number
  fat: number
  carb: number
  fiber: number
  sodium: number
  unitDesc: string
  unitGrams: number
  edibleRatio: number
  isCommon: number
}

export interface FoodCategory {
  id: number
  name: string
  sort: number
}

/** 饮食记录明细 */
export interface DietRecordItem {
  id?: number
  dietRecordId?: number
  foodItemId?: number
  foodName: string
  quantityG: number
  unit?: string
  calories: number
  protein: number
  fat: number
  carb: number
  fiber: number
  sodium: number
}

export interface DietRecord {
  id?: number
  recordDate: string
  mealType: string
  items: DietRecordItem[]
}

export interface DietItemRequest {
  foodItemId: number
  quantityG: number
  unit?: string
}

export interface DietSaveRequest {
  recordDate: string
  mealType: string
  items: DietItemRequest[]
}

export interface DietSummaryVO {
  calories: number
  protein: number
  fat: number
  carb: number
  fiber: number
  sodium: number
  meals: { mealType: string; calories: number }[]
}

export interface SuggestionItem {
  type: 'good' | 'info' | 'warn'
  title: string
  detail: string
  foods: { id: number; name: string }[]
}

export interface WeightPoint {
  date: string
  weight: number
}

export interface GoalProgressVO {
  goalType: string
  startWeight: number | null
  currentWeight: number | null
  targetWeight: number | null
  startDate: string | null
  deadline: string | null
  daysElapsed: number | null
  daysLeft: number | null
  weightLost: number | null
  weightRemaining: number | null
  avgDailyChange: number | null
  predictedReachDate: string | null
  onTrack: boolean | null
  suggestedDailyDeficit: number | null
  suggestion: string | null
  history: WeightPoint[]
}

/** 运动 */
export interface ExerciseType {
  id: number
  name: string
  met: number
  category: string
}

export interface ExerciseRecord {
  id?: number
  recordDate: string
  exerciseTypeId: number
  durationMin: number
  caloriesBurned: number
  note?: string
}

export interface ExerciseRecordVO extends ExerciseRecord {
  exerciseTypeName: string
  met: number
}

export interface ExerciseRecordRequest {
  exerciseTypeId: number
  durationMin: number
  note?: string
  recordDate?: string
}

export interface EnergyBalanceVO {
  date: string
  intakeCalories: number
  burnedCalories: number
  netCalories: number
  targetCalories: number | null
  remaining: number | null
}

/** 饮水 */
export interface WaterRecordVO {
  id: number
  amountMl: number
  recordTime: string
}

export interface WaterDayVO {
  date: string
  totalMl: number
  goalMl: number
  percent: number
  records: WaterRecordVO[]
}

export interface WaterAddRequest {
  amountMl: number
  recordDate?: string
}

/** 营养目标 */
export interface NutritionTarget {
  id?: number
  effectiveDate: string
  calories: number
  protein: number
  fat: number
  carb: number
  fiber: number
  sodium: number
  waterMl: number
  source: string
}

/** 仪表盘当日汇总 */
export interface DashboardSummary {
  date: string
  latestWeight: number | null
  targetWeight: number | null
  bmi: number | null
  weightDelta: number | null
  intake: NutritionTarget
  target: NutritionTarget
  exerciseBurned: number
  bmr: number
  waterDrunk: number
  waterGoal: number
  profileCompleted: boolean
}

/** 周报 */
export interface DailyWeight {
  date: string
  weight: number
}

export interface WeeklyReportVO {
  weekStart: string
  weekEnd: string
  avgWeight: number | null
  weightDelta: number | null
  nutritionPassRate: number
  waterPassRate: number
  exerciseTotal: number
  summary: string
  checkinDays: number
  dailyWeights: DailyWeight[]
}

/** 成就 */
export interface AchievementVO {
  code: string
  name: string
  desc: string
  icon: string
  achieved: boolean
  achievedDate: string | null
}
