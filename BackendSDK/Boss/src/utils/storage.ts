/**
 * 本地存储工具
 */
const STORAGE_PREFIX = 'beta_boss_';

export const storage = {
  /**
   * 保存数据
   */
  set<T>(key: string, value: T): void {
    try {
      localStorage.setItem(STORAGE_PREFIX + key, JSON.stringify(value));
    } catch (e) {
      console.error('Failed to save to localStorage:', e);
    }
  },

  /**
   * 获取数据
   */
  get<T>(key: string, defaultValue: T): T {
    try {
      const item = localStorage.getItem(STORAGE_PREFIX + key);
      if (item) {
        return JSON.parse(item);
      }
    } catch (e) {
      console.error('Failed to read from localStorage:', e);
    }
    return defaultValue;
  },

  /**
   * 删除数据
   */
  remove(key: string): void {
    localStorage.removeItem(STORAGE_PREFIX + key);
  },

  /**
   * 清除所有数据
   */
  clear(): void {
    const keysToRemove: string[] = [];
    for (let i = 0; i < localStorage.length; i++) {
      const key = localStorage.key(i);
      if (key && key.startsWith(STORAGE_PREFIX)) {
        keysToRemove.push(key);
      }
    }
    keysToRemove.forEach((key) => localStorage.removeItem(key));
  },
};
