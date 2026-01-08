import { BTBetaInfo, parseBetaInfo } from './BetaInfo';

/**
 * Beta检查响应
 */
export interface BTBetaResponse {
  eligible: boolean;
  betaInfo?: BTBetaInfo;
  ruleId?: string;
  message?: string;
}

export function parseBetaResponse(json: Record<string, unknown>): BTBetaResponse {
  return {
    eligible: (json.eligible as boolean) || false,
    betaInfo: json.betaInfo
      ? parseBetaInfo(json.betaInfo as Record<string, unknown>)
      : undefined,
    ruleId: json.ruleId as string | undefined,
    message: json.message as string | undefined,
  };
}
