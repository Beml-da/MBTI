interface ApiResponse<T> {
  code: string
  message: string
  data: T
}

export class ApiError extends Error {
  constructor(readonly status: number, readonly code: string, message: string) {
    super(message)
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch('/api' + path, {
    credentials: 'same-origin',
    cache: 'no-store',
    signal: AbortSignal.timeout(12000),
    ...init,
  })
  if (response.status === 204) return undefined as T
  const result: ApiResponse<T> = await response.json()
  if (!response.ok || result.code !== 'OK') {
    throw new ApiError(response.status, result.code, result.message || '请求未成功，请稍后重试。')
  }
  return result.data
}

export function get<T>(path: string) {
  return request<T>(path)
}

export async function post<T>(path: string, body: object) {
  // 登录和退出都会更换会话，提交前获取当前会话的令牌。
  const csrf = await get<{ headerName: string; token: string }>('/auth/csrf')
  return request<T>(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token },
    body: JSON.stringify(body),
  })
}
