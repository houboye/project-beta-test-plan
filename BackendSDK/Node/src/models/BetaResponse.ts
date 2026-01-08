import { BetaInfo } from './BetaInfo';

/**
 * Beta检查响应结果
 */
export interface BetaResponse {
  eligible: boolean;
  betaInfo?: BetaInfo;
  ruleId?: string;
  message?: string;
}

export function notEligible(message?: string): BetaResponse {
  return {
    eligible: false,
    message
  };
}

export function eligible(betaInfo: BetaInfo, ruleId: string): BetaResponse {
  return {
    eligible: true,
    betaInfo,
    ruleId
  };
}
