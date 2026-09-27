/**
 * JWT 前端解析工具。
 * 只解析 Payload 读过期时间，不做签名校验——安全判断以后端为准。
 */

function base64UrlDecode(segment: string): string {
  const base64 = segment.replace(/-/g, '+').replace(/_/g, '/')
  const padded = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=')
  const binary = window.atob(padded)
  const bytes = Uint8Array.from(binary, (ch) => ch.charCodeAt(0))
  return new TextDecoder('utf-8').decode(bytes)
}

/** 解析 JWT Payload，非法返回 null */
export function parseJwtPayload<T = Record<string, unknown>>(token: string): T | null {
  if (!token || token.split('.').length !== 3) {
    return null
  }
  try {
    return JSON.parse(base64UrlDecode(token.split('.')[1])) as T
  } catch {
    return null
  }
}

/** 读取 Token 过期时间戳（毫秒） */
export function getTokenExpireAt(token: string): number | null {
  const payload = parseJwtPayload<{ exp?: number }>(token)
  if (!payload || typeof payload.exp !== 'number') {
    return null
  }
  return payload.exp * 1000
}

/** 是否已过期（skewMs 可提前判定） */
export function isTokenExpired(token: string, skewMs = 0): boolean {
  const expireAt = getTokenExpireAt(token)
  if (expireAt === null) {
    return true
  }
  return Date.now() >= expireAt - skewMs
}
