// 与后端 PasswordPolicy 同步，注册和修改密码使用相同规则。
export function passwordError(value: string) {
  if (value.length < 8 || value.length > 32) return '密码需要 8–32 位字符'
  if (/\s/u.test(value)) return '密码中不能包含空格或其他空白字符'
  if (!/[A-Za-z]/.test(value) || !/[0-9]/.test(value)) return '密码需要同时包含字母和数字'
  if (new TextEncoder().encode(value).length > 72) return '密码的 UTF-8 长度不能超过 72 字节'
  return ''
}
