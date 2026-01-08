import React from 'react';
import { RuleFormData } from '../types';
import styles from './RuleForm.module.css';

interface RuleFormProps {
  formData: RuleFormData;
  onChange: (data: RuleFormData) => void;
  onSubmit: () => void;
  onCancel: () => void;
  isEditing: boolean;
  loading: boolean;
}

export const RuleForm: React.FC<RuleFormProps> = ({
  formData,
  onChange,
  onSubmit,
  onCancel,
  isEditing,
  loading,
}) => {
  const updateField = <K extends keyof RuleFormData>(
    field: K,
    value: RuleFormData[K]
  ) => {
    onChange({ ...formData, [field]: value });
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSubmit();
  };

  return (
    <form className={styles.form} onSubmit={handleSubmit}>
      <h2 className={styles.title}>
        {isEditing ? '编辑规则' : '创建规则'}
      </h2>

      {/* 基本信息 */}
      <section className={styles.section}>
        <h3>基本信息</h3>
        <div className={styles.field}>
          <label>规则名称</label>
          <input
            type="text"
            value={formData.name}
            onChange={(e) => updateField('name', e.target.value)}
            placeholder="请输入规则名称"
            required
          />
        </div>
      </section>

      {/* 白名单配置 */}
      <section className={styles.section}>
        <h3>白名单配置</h3>
        <div className={styles.checkbox}>
          <label>
            <input
              type="checkbox"
              checked={formData.whitelistEnabled}
              onChange={(e) => updateField('whitelistEnabled', e.target.checked)}
            />
            启用白名单模式
          </label>
          <span className={styles.hint}>
            启用后只有白名单中的用户可以参与测试，其他配置将被忽略
          </span>
        </div>
        {formData.whitelistEnabled && (
          <div className={styles.field}>
            <label>用户ID列表（每行一个）</label>
            <textarea
              value={formData.whitelist}
              onChange={(e) => updateField('whitelist', e.target.value)}
              placeholder="user_001&#10;user_002&#10;user_003"
              rows={5}
            />
          </div>
        )}
      </section>

      {/* 平台配置 */}
      {!formData.whitelistEnabled && (
        <section className={styles.section}>
          <h3>平台配置</h3>
          <div className={styles.checkbox}>
            <label>
              <input
                type="checkbox"
                checked={formData.singlePlatform}
                onChange={(e) => updateField('singlePlatform', e.target.checked)}
              />
              限制单一平台
            </label>
          </div>
          {formData.singlePlatform && (
            <div className={styles.field}>
              <label>目标平台</label>
              <select
                value={formData.targetPlatform}
                onChange={(e) =>
                  updateField('targetPlatform', e.target.value as 'iOS' | 'Android' | 'all')
                }
              >
                <option value="iOS">iOS</option>
                <option value="Android">Android</option>
              </select>
            </div>
          )}
        </section>
      )}

      {/* 版本配置 */}
      {!formData.whitelistEnabled && (
        <section className={styles.section}>
          <h3>版本配置</h3>
          <div className={styles.fieldRow}>
            <div className={styles.field}>
              <label>目标App版本</label>
              <input
                type="text"
                value={formData.targetAppVersion}
                onChange={(e) => updateField('targetAppVersion', e.target.value)}
                placeholder="例如: 1.0.0 或 1.0.*"
              />
            </div>
            <div className={styles.field}>
              <label>目标系统版本</label>
              <input
                type="text"
                value={formData.targetOsVersion}
                onChange={(e) => updateField('targetOsVersion', e.target.value)}
                placeholder="例如: 17.0 或 >=16.0"
              />
            </div>
          </div>
        </section>
      )}

      {/* 百分比配置 */}
      {!formData.whitelistEnabled && (
        <section className={styles.section}>
          <h3>百分比配置</h3>
          <div className={styles.checkbox}>
            <label>
              <input
                type="checkbox"
                checked={formData.activeUserPercentageEnabled}
                onChange={(e) =>
                  updateField('activeUserPercentageEnabled', e.target.checked)
                }
              />
              活跃用户百分比
            </label>
          </div>
          {formData.activeUserPercentageEnabled && (
            <div className={styles.field}>
              <input
                type="range"
                min="0"
                max="100"
                value={formData.activeUserPercentage}
                onChange={(e) =>
                  updateField('activeUserPercentage', parseInt(e.target.value))
                }
              />
              <span className={styles.rangeValue}>
                {formData.activeUserPercentage}%
              </span>
            </div>
          )}

          <div className={styles.checkbox}>
            <label>
              <input
                type="checkbox"
                checked={formData.totalUserPercentageEnabled}
                onChange={(e) =>
                  updateField('totalUserPercentageEnabled', e.target.checked)
                }
              />
              总用户百分比
            </label>
          </div>
          {formData.totalUserPercentageEnabled && (
            <div className={styles.field}>
              <input
                type="range"
                min="0"
                max="100"
                value={formData.totalUserPercentage}
                onChange={(e) =>
                  updateField('totalUserPercentage', parseInt(e.target.value))
                }
              />
              <span className={styles.rangeValue}>
                {formData.totalUserPercentage}%
              </span>
            </div>
          )}
        </section>
      )}

      {/* 时间窗口 */}
      {!formData.whitelistEnabled && (
        <section className={styles.section}>
          <h3>时间窗口</h3>
          <div className={styles.fieldRow}>
            <div className={styles.field}>
              <label>开始时间</label>
              <input
                type="datetime-local"
                value={formData.startTime}
                onChange={(e) => updateField('startTime', e.target.value)}
              />
            </div>
            <div className={styles.field}>
              <label>结束时间</label>
              <input
                type="datetime-local"
                value={formData.endTime}
                onChange={(e) => updateField('endTime', e.target.value)}
              />
            </div>
          </div>
        </section>
      )}

      {/* 弹窗配置 */}
      <section className={styles.section}>
        <h3>弹窗配置</h3>
        <div className={styles.field}>
          <label>标题</label>
          <input
            type="text"
            value={formData.betaTitle}
            onChange={(e) => updateField('betaTitle', e.target.value)}
            placeholder="弹窗标题"
            required
          />
        </div>
        <div className={styles.field}>
          <label>消息内容</label>
          <textarea
            value={formData.betaMessage}
            onChange={(e) => updateField('betaMessage', e.target.value)}
            placeholder="弹窗消息内容"
            rows={3}
            required
          />
        </div>
        <div className={styles.field}>
          <label>跳转链接</label>
          <input
            type="url"
            value={formData.actionUrl}
            onChange={(e) => updateField('actionUrl', e.target.value)}
            placeholder="https://testflight.apple.com/join/xxxxx"
            required
          />
        </div>
        <div className={styles.field}>
          <label>按钮文字</label>
          <input
            type="text"
            value={formData.buttonText}
            onChange={(e) => updateField('buttonText', e.target.value)}
            placeholder="按钮文字"
            required
          />
        </div>
      </section>

      {/* 操作按钮 */}
      <div className={styles.actions}>
        <button
          type="button"
          className={styles.cancelButton}
          onClick={onCancel}
          disabled={loading}
        >
          取消
        </button>
        <button
          type="submit"
          className={styles.submitButton}
          disabled={loading}
        >
          {loading ? '保存中...' : isEditing ? '更新规则' : '创建规则'}
        </button>
      </div>
    </form>
  );
};
