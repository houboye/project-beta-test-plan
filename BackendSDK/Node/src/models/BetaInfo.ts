/**
 * Beta测试信息
 */
export interface BetaInfo {
  title: string;
  message: string;
  actionUrl: string;
  buttonText: string;
}

export function createBetaInfo(data: Record<string, unknown>): BetaInfo {
  return {
    title: (data.title as string) || '',
    message: (data.message as string) || '',
    actionUrl: (data.actionUrl as string) || '',
    buttonText: (data.buttonText as string) || ''
  };
}
