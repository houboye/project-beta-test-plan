import React, { useState, useEffect, useCallback } from 'react';
import { Rule, RuleFormData } from './types';
import { api, ruleToFormData, getDefaultFormData } from './services/api';
import { RuleForm } from './components/RuleForm';
import { RuleList } from './components/RuleList';
import styles from './App.module.css';

type ViewMode = 'list' | 'create' | 'edit';

const App: React.FC = () => {
  const [rules, setRules] = useState<Rule[]>([]);
  const [viewMode, setViewMode] = useState<ViewMode>('list');
  const [editingRule, setEditingRule] = useState<Rule | null>(null);
  const [formData, setFormData] = useState<RuleFormData>(getDefaultFormData());
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchRules = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await api.getRules();
      setRules(data);
    } catch (e) {
      setError('获取规则列表失败，请检查后端服务是否运行');
      console.error(e);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchRules();
  }, [fetchRules]);

  const handleCreate = () => {
    setFormData(getDefaultFormData());
    setEditingRule(null);
    setViewMode('create');
  };

  const handleEdit = (rule: Rule) => {
    setFormData(ruleToFormData(rule));
    setEditingRule(rule);
    setViewMode('edit');
  };

  const handleCancel = () => {
    setViewMode('list');
    setEditingRule(null);
    setFormData(getDefaultFormData());
  };

  const handleSubmit = async () => {
    setLoading(true);
    setError(null);
    try {
      if (editingRule) {
        await api.updateRule(editingRule.id, formData);
      } else {
        await api.createRule(formData);
      }
      await fetchRules();
      handleCancel();
    } catch (e) {
      setError(editingRule ? '更新规则失败' : '创建规则失败');
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id: string) => {
    setLoading(true);
    setError(null);
    try {
      await api.deleteRule(id);
      await fetchRules();
    } catch (e) {
      setError('删除规则失败');
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const handleToggle = async (id: string, enabled: boolean) => {
    setLoading(true);
    setError(null);
    try {
      if (enabled) {
        await api.enableRule(id);
      } else {
        await api.disableRule(id);
      }
      await fetchRules();
    } catch (e) {
      setError(enabled ? '启用规则失败' : '禁用规则失败');
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.app}>
      <header className={styles.header}>
        <div className={styles.headerContent}>
          <div className={styles.logo}>
            <span className={styles.logoIcon}>⭐</span>
            <h1>Beta Testing 管理系统</h1>
          </div>
          <div className={styles.headerActions}>
            {viewMode === 'list' && (
              <button
                className={styles.createButton}
                onClick={handleCreate}
                disabled={loading}
              >
                + 创建规则
              </button>
            )}
          </div>
        </div>
      </header>

      <main className={styles.main}>
        {error && (
          <div className={styles.error}>
            <span>⚠️</span>
            {error}
            <button onClick={() => setError(null)}>✕</button>
          </div>
        )}

        {viewMode === 'list' ? (
          <div className={styles.listContainer}>
            <div className={styles.listHeader}>
              <h2>规则列表</h2>
              <span className={styles.count}>{rules.length} 条规则</span>
            </div>
            <RuleList
              rules={rules}
              onEdit={handleEdit}
              onDelete={handleDelete}
              onToggle={handleToggle}
              loading={loading}
            />
          </div>
        ) : (
          <div className={styles.formContainer}>
            <RuleForm
              formData={formData}
              onChange={setFormData}
              onSubmit={handleSubmit}
              onCancel={handleCancel}
              isEditing={viewMode === 'edit'}
              loading={loading}
            />
          </div>
        )}
      </main>

      <footer className={styles.footer}>
        <p>Beta Testing SDK 管理系统 v1.0.0</p>
      </footer>
    </div>
  );
};

export default App;
