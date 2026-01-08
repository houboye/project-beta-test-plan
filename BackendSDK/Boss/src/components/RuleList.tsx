import React from 'react';
import { Rule } from '../types';
import styles from './RuleList.module.css';

interface RuleListProps {
  rules: Rule[];
  onEdit: (rule: Rule) => void;
  onDelete: (id: string) => void;
  onToggle: (id: string, enabled: boolean) => void;
  loading: boolean;
}

export const RuleList: React.FC<RuleListProps> = ({
  rules,
  onEdit,
  onDelete,
  onToggle,
  loading,
}) => {
  const formatDate = (timestamp: number) => {
    if (!timestamp) return '-';
    return new Date(timestamp).toLocaleString('zh-CN');
  };

  if (rules.length === 0) {
    return (
      <div className={styles.empty}>
        <span className={styles.emptyIcon}>📋</span>
        <p>暂无规则</p>
        <p className={styles.emptyHint}>点击上方按钮创建第一条规则</p>
      </div>
    );
  }

  return (
    <div className={styles.list}>
      {rules.map((rule) => (
        <div
          key={rule.id}
          className={`${styles.card} ${rule.enabled ? styles.enabled : ''}`}
        >
          <div className={styles.header}>
            <div className={styles.titleRow}>
              <h3 className={styles.name}>{rule.name}</h3>
              <span
                className={`${styles.status} ${
                  rule.enabled ? styles.active : styles.inactive
                }`}
              >
                {rule.enabled ? '已启用' : '未启用'}
              </span>
            </div>
            <div className={styles.meta}>
              <span>创建于 {formatDate(rule.createdAt)}</span>
              <span>•</span>
              <span>更新于 {formatDate(rule.updatedAt)}</span>
            </div>
          </div>

          <div className={styles.body}>
            <div className={styles.tags}>
              {rule.whitelistEnabled && (
                <span className={styles.tag}>白名单模式</span>
              )}
              {rule.singlePlatform && (
                <span className={styles.tag}>{rule.targetPlatform}</span>
              )}
              {rule.targetAppVersion && (
                <span className={styles.tag}>v{rule.targetAppVersion}</span>
              )}
              {rule.activeUserPercentageEnabled && (
                <span className={styles.tag}>
                  活跃用户 {rule.activeUserPercentage}%
                </span>
              )}
              {rule.totalUserPercentageEnabled && (
                <span className={styles.tag}>
                  总用户 {rule.totalUserPercentage}%
                </span>
              )}
            </div>

            <div className={styles.betaInfo}>
              <strong>{rule.betaInfo.title}</strong>
              <p>{rule.betaInfo.message}</p>
              <a
                href={rule.betaInfo.actionUrl}
                target="_blank"
                rel="noopener noreferrer"
              >
                {rule.betaInfo.actionUrl}
              </a>
            </div>
          </div>

          <div className={styles.actions}>
            <button
              className={`${styles.toggleButton} ${
                rule.enabled ? styles.disable : styles.enable
              }`}
              onClick={() => onToggle(rule.id, !rule.enabled)}
              disabled={loading}
            >
              {rule.enabled ? '禁用' : '启用'}
            </button>
            <button
              className={styles.editButton}
              onClick={() => onEdit(rule)}
              disabled={loading}
            >
              编辑
            </button>
            <button
              className={styles.deleteButton}
              onClick={() => {
                if (window.confirm('确定要删除这条规则吗？')) {
                  onDelete(rule.id);
                }
              }}
              disabled={loading}
            >
              删除
            </button>
          </div>
        </div>
      ))}
    </div>
  );
};
