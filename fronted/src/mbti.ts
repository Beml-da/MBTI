// 每行对应手选网格中的一组。API、表单与本地存储始终用四字母代码。
export const personalities = [
  { code: 'INTJ', name: '建筑师', group: 'NT' },
  { code: 'INTP', name: '逻辑学家', group: 'NT' },
  { code: 'ENTJ', name: '指挥官', group: 'NT' },
  { code: 'ENTP', name: '辩论家', group: 'NT' },
  { code: 'INFJ', name: '提倡者', group: 'NF' },
  { code: 'INFP', name: '调停者', group: 'NF' },
  { code: 'ENFJ', name: '主人公', group: 'NF' },
  { code: 'ENFP', name: '竞选者', group: 'NF' },
  { code: 'ISTJ', name: '物流师', group: 'SJ' },
  { code: 'ISFJ', name: '守卫者', group: 'SJ' },
  { code: 'ESTJ', name: '总经理', group: 'SJ' },
  { code: 'ESFJ', name: '执政官', group: 'SJ' },
  { code: 'ISTP', name: '鉴赏家', group: 'SP' },
  { code: 'ISFP', name: '探险家', group: 'SP' },
  { code: 'ESTP', name: '企业家', group: 'SP' },
  { code: 'ESFP', name: '表演者', group: 'SP' },
] as const

const byCode = new Map<string, typeof personalities[number]>(personalities.map(item => [item.code, item]))

export function mbtiGroup(code?: string | null) {
  return code ? byCode.get(code)?.group : undefined
}

export function mbtiLabel(code: string) {
  const item = byCode.get(code)
  return item ? item.name + '·' + item.code : code
}
