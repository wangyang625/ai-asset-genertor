/**
 * 2D游戏素材生成器 - 前端交互逻辑
 * @author PixelForge Team
 * @version 1.0.0
 */

// ========================================
// 配置常量
// ========================================
const CONFIG = {
    API_BASE_URL: '/api',
    MAX_PROMPT_LENGTH: 200,
    DEFAULT_PAGE_SIZE: 8,
    TOAST_DURATION: 3000
};

// ========================================
// 状态管理
// ========================================
const state = {
    // 当前选中的配置
    selectedStyle: null,
    selectedSize: null,
    selectedType: 'character',
    selectedLevel: 3,
    
    // 当前生成的素材
    currentAsset: null,
    
    // 分页状态
    currentPage: 1,
    totalPages: 1,
    
    // 加载状态
    isLoading: false
};

// ========================================
// DOM 元素引用
// ========================================
const elements = {
    // 风格和尺寸
    styleGrid: document.getElementById('styleGrid'),
    sizeGrid: document.getElementById('sizeGrid'),
    
    // 类型和等级
    typeSelector: document.getElementById('typeSelector'),
    levelSelector: document.getElementById('levelSelector'),
    
    // 提示词
    promptInput: document.getElementById('promptInput'),
    charCount: document.getElementById('charCount'),
    
    // 生成按钮
    generateBtn: document.getElementById('generateBtn'),
    
    // 预览区域
    previewArea: document.getElementById('previewArea'),
    resultInfo: document.getElementById('resultInfo'),
    actionButtons: document.getElementById('actionButtons'),
    
    // 操作按钮
    downloadBtn: document.getElementById('downloadBtn'),
    copyBtn: document.getElementById('copyBtn'),
    
    // 历史记录
    historyGrid: document.getElementById('historyGrid'),
    refreshHistory: document.getElementById('refreshHistory'),
    pagination: document.getElementById('pagination'),
    prevPage: document.getElementById('prevPage'),
    nextPage: document.getElementById('nextPage'),
    currentPage: document.getElementById('currentPage'),
    
    // Toast 容器
    toastContainer: document.getElementById('toastContainer'),
    
    // 模态框
    modalOverlay: document.getElementById('modalOverlay'),
    modal: document.getElementById('modal'),
    modalTitle: document.getElementById('modalTitle'),
    modalBody: document.getElementById('modalBody'),
    modalClose: document.getElementById('modalClose')
};

// ========================================
// 工具函数
// ========================================

/**
 * 显示 Toast 通知
 * @param {string} message - 消息内容
 * @param {string} type - 类型: success, error, warning
 */
function showToast(message, type = 'success') {
    const icons = {
        success: '✓',
        error: '✕',
        warning: '⚠'
    };
    
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `
        <span class="toast-icon">${icons[type]}</span>
        <span class="toast-message">${message}</span>
    `;
    
    elements.toastContainer.appendChild(toast);
    
    setTimeout(() => {
        toast.style.animation = 'slideIn 0.3s ease reverse';
        setTimeout(() => toast.remove(), 300);
    }, CONFIG.TOAST_DURATION);
}

/**
 * 发送 API 请求
 * @param {string} url - 请求地址
 * @param {object} options - 请求配置
 * @returns {Promise<object>} - 响应数据
 */
async function fetchAPI(url, options = {}) {
    try {
        const response = await fetch(CONFIG.API_BASE_URL + url, {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            },
            ...options
        });
        
        const data = await response.json();
        
        if (data.code !== 200) {
            throw new Error(data.message || '请求失败');
        }
        
        return data.data;
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

/**
 * 格式化日期
 * @param {string} dateStr - 日期字符串
 * @returns {string} - 格式化后的日期
 */
function formatDate(dateStr) {
    const date = new Date(dateStr);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

/**
 * 获取素材类型中文名
 * @param {string} type - 类型代码
 * @returns {string} - 中文名
 */
function getTypeName(type) {
    const types = {
        'character': '角色',
        'ui': 'UI',
        'item': '道具'
    };
    return types[type] || type;
}

// ========================================
// 风格和尺寸加载
// ========================================

/**
 * 加载风格列表
 */
async function loadStyles() {
    try {
        const styles = await fetchAPI('/style/list');
        renderStyles(styles);
    } catch (error) {
        showToast('加载风格列表失败', 'error');
        // 使用模拟数据
        renderStyles(getMockStyles());
    }
}

/**
 * 渲染风格列表
 * @param {Array} styles - 风格数据
 */
function renderStyles(styles) {
    elements.styleGrid.innerHTML = styles.map(style => `
        <div class="style-card ${style.isDefault ? 'active' : ''}" data-id="${style.id}">
            <div class="style-name">${style.styleName}</div>
        </div>
    `).join('');
    
    // 设置默认选中
    const defaultStyle = styles.find(s => s.isDefault) || styles[0];
    if (defaultStyle) {
        state.selectedStyle = defaultStyle.id;
    }
    
    // 绑定点击事件
    elements.styleGrid.querySelectorAll('.style-card').forEach(card => {
        card.addEventListener('click', () => selectStyle(card));
    });
}

/**
 * 选择风格
 * @param {HTMLElement} card - 风格卡片元素
 */
function selectStyle(card) {
    elements.styleGrid.querySelectorAll('.style-card').forEach(c => c.classList.remove('active'));
    card.classList.add('active');
    state.selectedStyle = parseInt(card.dataset.id);
}

/**
 * 加载尺寸列表
 */
async function loadSizes() {
    try {
        const sizes = await fetchAPI('/size/list');
        renderSizes(sizes);
    } catch (error) {
        showToast('加载尺寸列表失败', 'error');
        // 使用模拟数据
        renderSizes(getMockSizes());
    }
}

/**
 * 渲染尺寸列表
 * @param {Array} sizes - 尺寸数据
 */
function renderSizes(sizes) {
    elements.sizeGrid.innerHTML = sizes.map(size => `
        <div class="size-card ${size.isDefault ? 'active' : ''}" data-id="${size.id}">
            <div class="size-name">${size.sizeName}</div>
            <div class="size-dimension">${size.width}×${size.height}</div>
        </div>
    `).join('');
    
    // 设置默认选中
    const defaultSize = sizes.find(s => s.isDefault) || sizes[0];
    if (defaultSize) {
        state.selectedSize = defaultSize.id;
    }
    
    // 绑定点击事件
    elements.sizeGrid.querySelectorAll('.size-card').forEach(card => {
        card.addEventListener('click', () => selectSize(card));
    });
}

/**
 * 选择尺寸
 * @param {HTMLElement} card - 尺寸卡片元素
 */
function selectSize(card) {
    elements.sizeGrid.querySelectorAll('.size-card').forEach(c => c.classList.remove('active'));
    card.classList.add('active');
    state.selectedSize = parseInt(card.dataset.id);
}

// ========================================
// 类型和等级选择
// ========================================

/**
 * 初始化类型选择器
 */
function initTypeSelector() {
    elements.typeSelector.querySelectorAll('.type-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            elements.typeSelector.querySelectorAll('.type-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            state.selectedType = btn.dataset.type;
        });
    });
}

/**
 * 初始化等级选择器
 */
function initLevelSelector() {
    elements.levelSelector.querySelectorAll('.level-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            elements.levelSelector.querySelectorAll('.level-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            state.selectedLevel = parseInt(btn.dataset.level);
        });
    });
}

// ========================================
// 提示词输入
// ========================================

/**
 * 初始化提示词输入
 */
function initPromptInput() {
    // 字符计数
    elements.promptInput.addEventListener('input', () => {
        const length = elements.promptInput.value.length;
        elements.charCount.textContent = length;
        
        if (length > CONFIG.MAX_PROMPT_LENGTH) {
            elements.charCount.style.color = 'var(--danger)';
        } else {
            elements.charCount.style.color = '';
        }
    });
    
    // 快捷描述标签
    document.querySelectorAll('.suggestion-tag').forEach(tag => {
        tag.addEventListener('click', () => {
            elements.promptInput.value = tag.dataset.prompt;
            elements.charCount.textContent = tag.dataset.prompt.length;
        });
    });
}

// ========================================
// 素材生成
// ========================================

/**
 * 生成素材
 */
async function generateAsset() {
    const prompt = elements.promptInput.value.trim();
    
    // 验证
    if (!prompt) {
        showToast('请输入素材描述', 'warning');
        elements.promptInput.focus();
        return;
    }
    
    if (!state.selectedStyle) {
        showToast('请选择风格', 'warning');
        return;
    }
    
    if (!state.selectedSize) {
        showToast('请选择尺寸', 'warning');
        return;
    }
    
    // 设置加载状态
    state.isLoading = true;
    elements.generateBtn.classList.add('loading');
    
    try {
        const result = await fetchAPI('/generate', {
            method: 'POST',
            body: JSON.stringify({
                prompt: prompt,
                styleId: state.selectedStyle,
                sizeId: state.selectedSize,
                level: state.selectedLevel,
                assetType: state.selectedType
            })
        });
        
        // 更新当前素材
        state.currentAsset = result;
        
        // 显示预览
        renderPreview(result);
        
        showToast('素材生成成功！', 'success');
        
        // 刷新历史记录
        loadHistory();
        
    } catch (error) {
        showToast('生成失败：' + error.message, 'error');
    } finally {
        state.isLoading = false;
        elements.generateBtn.classList.remove('loading');
    }
}

/**
 * 渲染预览
 * @param {object} asset - 素材数据
 */
function renderPreview(asset) {
    // 更新预览区域
    elements.previewArea.innerHTML = `
        <img src="${asset.imageUrl}" alt="生成的素材" class="preview-image">
    `;
    elements.previewArea.classList.add('has-image');
    
    // 更新结果信息
    document.getElementById('resultStyle').textContent = asset.styleName || '-';
    document.getElementById('resultSize').textContent = asset.sizeName || '-';
    document.getElementById('resultLevel').textContent = '⭐'.repeat(asset.level || state.selectedLevel);
    document.getElementById('resultType').textContent = getTypeName(state.selectedType);
    
    // 显示结果信息和操作按钮
    elements.resultInfo.style.display = 'grid';
    elements.actionButtons.style.display = 'flex';
}

// ========================================
// 下载和复制
// ========================================

/**
 * 下载素材
 */
async function downloadAsset() {
    if (!state.currentAsset) {
        showToast('没有可下载的素材', 'warning');
        return;
    }
    
    try {
        const response = await fetch(CONFIG.API_BASE_URL + '/download/' + state.currentAsset.id);
        const blob = await response.blob();
        
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `asset_${state.currentAsset.id}.png`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(url);
        
        showToast('下载成功！', 'success');
    } catch (error) {
        showToast('下载失败', 'error');
    }
}

/**
 * 复制图片到剪贴板
 */
async function copyImageToClipboard() {
    if (!state.currentAsset) {
        showToast('没有可复制的素材', 'warning');
        return;
    }
    
    try {
        const response = await fetch(state.currentAsset.imageUrl);
        const blob = await response.blob();
        
        await navigator.clipboard.write([
            new ClipboardItem({ 'image/png': blob })
        ]);
        
        showToast('图片已复制到剪贴板', 'success');
    } catch (error) {
        showToast('复制失败，请手动保存', 'error');
    }
}

// ========================================
// 历史记录
// ========================================

/**
 * 加载历史记录
 */
async function loadHistory() {
    try {
        const result = await fetchAPI(`/record/list?pageNum=${state.currentPage}&pageSize=${CONFIG.DEFAULT_PAGE_SIZE}`);
        renderHistory(result.records || result.list || result);
        
        // 更新分页
        state.totalPages = result.pages || result.totalPages || 1;
        updatePagination();
    } catch (error) {
        // 使用模拟数据
        renderHistory(getMockHistory());
    }
}

/**
 * 渲染历史记录
 * @param {Array} records - 历史记录数据
 */
function renderHistory(records) {
    if (!records || records.length === 0) {
        elements.historyGrid.innerHTML = `
            <div class="history-empty">
                <p>暂无生成记录</p>
            </div>
        `;
        return;
    }
    
    elements.historyGrid.innerHTML = records.map(record => `
        <div class="history-card" data-id="${record.id}">
            <img src="${record.imageUrl}" alt="${record.userPrompt}" class="history-card-image">
            <div class="history-card-info">
                <div class="history-card-prompt">${record.userPrompt}</div>
            </div>
            <div class="history-card-level">Lv.${record.level}</div>
        </div>
    `).join('');
    
    // 绑定点击事件
    elements.historyGrid.querySelectorAll('.history-card').forEach(card => {
        card.addEventListener('click', () => showAssetDetail(parseInt(card.dataset.id)));
    });
}

/**
 * 更新分页状态
 */
function updatePagination() {
    elements.currentPage.textContent = state.currentPage;
    elements.prevPage.disabled = state.currentPage <= 1;
    elements.nextPage.disabled = state.currentPage >= state.totalPages;
}

/**
 * 显示素材详情
 * @param {number} id - 素材ID
 */
async function showAssetDetail(id) {
    try {
        const record = await fetchAPI(`/record/${id}`);
        
        elements.modalTitle.textContent = '素材详情';
        elements.modalBody.innerHTML = `
            <img src="${record.imageUrl}" alt="${record.userPrompt}" class="modal-image">
            <div class="modal-info">
                <div class="modal-info-row">
                    <span class="modal-info-label">描述：</span>
                    <span class="modal-info-value">${record.userPrompt}</span>
                </div>
                <div class="modal-info-row">
                    <span class="modal-info-label">风格：</span>
                    <span class="modal-info-value">${record.styleName || '-'}</span>
                </div>
                <div class="modal-info-row">
                    <span class="modal-info-label">尺寸：</span>
                    <span class="modal-info-value">${record.sizeName || '-'}</span>
                </div>
                <div class="modal-info-row">
                    <span class="modal-info-label">等级：</span>
                    <span class="modal-info-value">${'⭐'.repeat(record.level)}</span>
                </div>
                <div class="modal-info-row">
                    <span class="modal-info-label">类型：</span>
                    <span class="modal-info-value">${getTypeName(record.assetType)}</span>
                </div>
                <div class="modal-info-row">
                    <span class="modal-info-label">生成时间：</span>
                    <span class="modal-info-value">${formatDate(record.createTime)}</span>
                </div>
            </div>
            <div class="modal-actions">
                <button class="action-btn download-btn" onclick="downloadAssetById(${record.id})">
                    <span class="btn-icon">📥</span>
                    下载 PNG
                </button>
            </div>
        `;
        
        openModal();
    } catch (error) {
        showToast('加载详情失败', 'error');
    }
}

/**
 * 通过ID下载素材
 * @param {number} id - 素材ID
 */
async function downloadAssetById(id) {
    try {
        const response = await fetch(CONFIG.API_BASE_URL + '/download/' + id);
        const blob = await response.blob();
        
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `asset_${id}.png`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(url);
        
        showToast('下载成功！', 'success');
    } catch (error) {
        showToast('下载失败', 'error');
    }
}

// ========================================
// 模态框控制
// ========================================

/**
 * 打开模态框
 */
function openModal() {
    elements.modalOverlay.classList.add('active');
    document.body.style.overflow = 'hidden';
}

/**
 * 关闭模态框
 */
function closeModal() {
    elements.modalOverlay.classList.remove('active');
    document.body.style.overflow = '';
}

// ========================================
// 模拟数据（开发测试用）
// ========================================

function getMockStyles() {
    return [
        { id: 1, styleName: '像素风', isDefault: true },
        { id: 2, styleName: '卡通', isDefault: false },
        { id: 3, styleName: '写实', isDefault: false },
        { id: 4, styleName: '赛博朋克', isDefault: false },
        { id: 5, styleName: '水墨风', isDefault: false },
        { id: 6, styleName: '日系', isDefault: false }
    ];
}

function getMockSizes() {
    return [
        { id: 1, sizeName: '图标', width: 64, height: 64, isDefault: false },
        { id: 2, sizeName: '角色', width: 256, height: 256, isDefault: true },
        { id: 3, sizeName: '道具', width: 128, height: 128, isDefault: false },
        { id: 4, sizeName: '背景', width: 1920, height: 1080, isDefault: false }
    ];
}

function getMockHistory() {
    return [
        {
            id: 1,
            userPrompt: '手持长剑的骑士',
            imageUrl: 'data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" width="150" height="150" viewBox="0 0 150 150"><rect fill="%231a1a25" width="150" height="150"/><text x="75" y="80" text-anchor="middle" fill="%2300f0ff" font-size="40">⚔️</text></svg>',
            level: 3,
            assetType: 'character',
            createTime: new Date().toISOString()
        },
        {
            id: 2,
            userPrompt: '魔法师施法',
            imageUrl: 'data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" width="150" height="150" viewBox="0 0 150 150"><rect fill="%231a1a25" width="150" height="150"/><text x="75" y="80" text-anchor="middle" fill="%23ff00ff" font-size="40">🧙</text></svg>',
            level: 4,
            assetType: 'character',
            createTime: new Date().toISOString()
        },
        {
            id: 3,
            userPrompt: '像素风格的宝箱',
            imageUrl: 'data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" width="150" height="150" viewBox="0 0 150 150"><rect fill="%231a1a25" width="150" height="150"/><text x="75" y="80" text-anchor="middle" fill="%23ffff00" font-size="40">📦</text></svg>',
            level: 2,
            assetType: 'item',
            createTime: new Date().toISOString()
        }
    ];
}

// ========================================
// 事件绑定
// ========================================

function bindEvents() {
    // 生成按钮
    elements.generateBtn.addEventListener('click', generateAsset);
    
    // 下载和复制
    elements.downloadBtn.addEventListener('click', downloadAsset);
    elements.copyBtn.addEventListener('click', copyImageToClipboard);
    
    // 历史记录刷新
    elements.refreshHistory.addEventListener('click', loadHistory);
    
    // 分页
    elements.prevPage.addEventListener('click', () => {
        if (state.currentPage > 1) {
            state.currentPage--;
            loadHistory();
        }
    });
    
    elements.nextPage.addEventListener('click', () => {
        if (state.currentPage < state.totalPages) {
            state.currentPage++;
            loadHistory();
        }
    });
    
    // 模态框关闭
    elements.modalClose.addEventListener('click', closeModal);
    elements.modalOverlay.addEventListener('click', (e) => {
        if (e.target === elements.modalOverlay) {
            closeModal();
        }
    });
    
    // 键盘事件
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            closeModal();
        }
        
        // Ctrl/Cmd + Enter 生成
        if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
            generateAsset();
        }
    });
}

// ========================================
// 初始化
// ========================================

function init() {
    // 加载配置数据
    loadStyles();
    loadSizes();
    
    // 初始化交互
    initTypeSelector();
    initLevelSelector();
    initPromptInput();
    
    // 绑定事件
    bindEvents();
    
    // 加载历史记录
    loadHistory();
    
    console.log('🎮 PixelForge - 2D游戏素材生成器已启动');
}

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', init);
