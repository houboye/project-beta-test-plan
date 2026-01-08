import React from 'react';
import {
  Modal,
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  Dimensions,
} from 'react-native';
import { BTBetaInfo } from '../models/BetaInfo';

interface PopupModalProps {
  visible: boolean;
  betaInfo: BTBetaInfo;
  onAction: () => void;
  onDismiss: () => void;
}

/**
 * 默认弹窗组件
 */
export const PopupModal: React.FC<PopupModalProps> = ({
  visible,
  betaInfo,
  onAction,
  onDismiss,
}) => {
  return (
    <Modal
      visible={visible}
      transparent
      animationType="fade"
      onRequestClose={onDismiss}
    >
      <TouchableOpacity
        style={styles.overlay}
        activeOpacity={1}
        onPress={onDismiss}
      >
        <TouchableOpacity activeOpacity={1} onPress={() => {}}>
          <View style={styles.container}>
            {/* 图标 */}
            <View style={styles.iconContainer}>
              <Text style={styles.icon}>⭐</Text>
            </View>

            {/* 标题 */}
            <Text style={styles.title}>{betaInfo.title}</Text>

            {/* 消息 */}
            <Text style={styles.message}>{betaInfo.message}</Text>

            {/* 操作按钮 */}
            <TouchableOpacity
              style={styles.actionButton}
              onPress={() => {
                onDismiss();
                onAction();
              }}
            >
              <Text style={styles.actionButtonText}>{betaInfo.buttonText}</Text>
            </TouchableOpacity>

            {/* 关闭按钮 */}
            <TouchableOpacity style={styles.closeButton} onPress={onDismiss}>
              <Text style={styles.closeButtonText}>稍后再说</Text>
            </TouchableOpacity>
          </View>
        </TouchableOpacity>
      </TouchableOpacity>
    </Modal>
  );
};

const { width } = Dimensions.get('window');

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(0, 0, 0, 0.5)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  container: {
    width: Math.min(width - 64, 320),
    backgroundColor: '#fff',
    borderRadius: 16,
    padding: 24,
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.15,
    shadowRadius: 12,
    elevation: 8,
  },
  iconContainer: {
    width: 60,
    height: 60,
    borderRadius: 30,
    backgroundColor: 'rgba(0, 122, 255, 0.1)',
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 16,
  },
  icon: {
    fontSize: 32,
  },
  title: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#1a1a1a',
    textAlign: 'center',
    marginBottom: 12,
  },
  message: {
    fontSize: 15,
    color: '#666',
    textAlign: 'center',
    marginBottom: 24,
    lineHeight: 22,
  },
  actionButton: {
    width: '100%',
    height: 50,
    backgroundColor: '#007AFF',
    borderRadius: 12,
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 12,
  },
  actionButtonText: {
    fontSize: 17,
    fontWeight: '600',
    color: '#fff',
  },
  closeButton: {
    padding: 8,
  },
  closeButtonText: {
    fontSize: 15,
    color: '#808080',
  },
});
