/**
 * Beta测试信息
 */
export interface BTBetaInfo {
  title: string;
  message: string;
  actionUrl: string;
  buttonText: string;
}

export function parseBetaInfo(json: Record<string, unknown>): BTBetaInfo {
  return {
    title: (json.title as string) || '',
    message: (json.message as string) || '',
    actionUrl: (json.actionUrl as string) || '',
    buttonText: (json.buttonText as string) || '',
  };
}
