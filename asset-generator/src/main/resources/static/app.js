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
    DEFAULT_PAGE_SIZE: 14,
    TOAST_DURATION: 3000
};

// ========================================
// 状态管理
// ========================================
const state = {
    selectedStyle: null,
    selectedType: 'character',
    selectedLevel: 3,
    currentAsset: null,
    currentPage: 1,
    totalPages: 1,
    isLoading: false
};

// ========================================
// DOM 元素引用
// ========================================
const elements = {
    styleGrid: document.getElementById('styleGrid'),
    typeSelector: document.getElementById('typeSelector'),
    levelSelector: document.getElementById('levelSelector'),
    promptInput: document.getElementById('promptInput'),
    charCount: document.getElementById('charCount'),
    generateBtn: document.getElementById('generateBtn'),
    previewArea: document.getElementById('previewArea'),
    resultInfo: document.getElementById('resultInfo'),
    actionButtons: document.getElementById('actionButtons'),
    downloadBtn: document.getElementById('downloadBtn'),
    copyBtn: document.getElementById('copyBtn'),
    historyGrid: document.getElementById('historyGrid'),
    refreshHistory: document.getElementById('refreshHistory'),
    pagination: document.getElementById('pagination'),
    prevPage: document.getElementById('prevPage'),
    nextPage: document.getElementById('nextPage'),
    currentPage: document.getElementById('currentPage'),
    toastContainer: document.getElementById('toastContainer'),
    modalOverlay: document.getElementById('modalOverlay'),
    modal: document.getElementById('modal'),
    modalTitle: document.getElementById('modalTitle'),
    modalBody: document.getElementById('modalBody'),
    modalClose: document.getElementById('modalClose')
};

// ========================================
// 工具函数
// ========================================
function showToast(message, type = 'success') {
    const icons = { success: '✓', error: '✕', warning: '⚠' };
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `<span class="toast-icon">${icons[type]}</span><span class="toast-message">${message}</span>`;
    elements.toastContainer.appendChild(toast);
    setTimeout(() => { toast.style.animation = 'slideIn 0.3s ease reverse'; setTimeout(() => toast.remove(), 300); }, CONFIG.TOAST_DURATION);
}

async function fetchAPI(url, options = {}) {
    try {
        const response = await fetch(CONFIG.API_BASE_URL + url, {
            headers: { 'Content-Type': 'application/json', ...options.headers },
            ...options
        });
        const data = await response.json();
        if (data.code !== 200) throw new Error(data.message || '请求失败');
        return data.data;
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

function formatDate(dateStr) {
    const date = new Date(dateStr);
    return date.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' });
}

function getTypeName(type) {
    const types = { 'character': '角色', 'ui': 'UI', 'item': '道具' };
    return types[type] || type;
}

// ========================================
// 风格加载（只加载风格，不加载尺寸）
// ========================================
async function loadStyles() {
    try {
        const styles = await fetchAPI('/style/list');
        renderStyles(styles);
    } catch (error) {
        showToast('加载风格列表失败', 'error');
        renderStyles(getMockStyles());
    }
}

function renderStyles(styles) {
    elements.styleGrid.innerHTML = styles.map(style => `
        <div class="style-card ${style.isDefault ? 'active' : ''}" data-id="${style.id}">
            <div class="style-name">${style.styleName}</div>
        </div>
    `).join('');

    const defaultStyle = styles.find(s => s.isDefault) || styles[0];
    if (defaultStyle) state.selectedStyle = defaultStyle.id;

    elements.styleGrid.querySelectorAll('.style-card').forEach(card => {
        card.addEventListener('click', () => selectStyle(card));
    });
}

function selectStyle(card) {
    elements.styleGrid.querySelectorAll('.style-card').forEach(c => c.classList.remove('active'));
    card.classList.add('active');
    state.selectedStyle = parseInt(card.dataset.id);
}

// ========================================
// 类型 & 等级
// ========================================
function initTypeSelector() {
    elements.typeSelector.querySelectorAll('.type-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            elements.typeSelector.querySelectorAll('.type-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            state.selectedType = btn.dataset.type;
        });
    });
}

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
// 提示词
// ========================================
function initPromptInput() {
    elements.promptInput.addEventListener('input', () => {
        const len = elements.promptInput.value.length;
        elements.charCount.textContent = len;
        elements.charCount.style.color = len > CONFIG.MAX_PROMPT_LENGTH ? 'var(--danger)' : '';
    });

    document.querySelectorAll('.suggestion-tag').forEach(tag => {
        tag.addEventListener('click', () => {
            elements.promptInput.value = tag.dataset.prompt;
            elements.charCount.textContent = tag.dataset.prompt.length;
        });
    });
}

// ========================================
// 生成素材（彻底去掉 size）
// ========================================
async function generateAsset() {
    const prompt = elements.promptInput.value.trim();

    // 只校验：描述 + 风格
    if (!prompt) {
        showToast('请输入素材描述', 'warning');
        elements.promptInput.focus();
        return;
    }
    if (!state.selectedStyle) {
        showToast('请选择风格', 'warning');
        return;
    }

    // 开始生成
    state.isLoading = true;
    elements.generateBtn.classList.add('loading');

    try {
        const result = await fetchAPI('/generate', {
            method: 'POST',
            body: JSON.stringify({
                prompt: prompt,
                styleId: state.selectedStyle,
                sizeId: 1,
                level: state.selectedLevel,
                assetType: state.selectedType
            })
        });

        state.currentAsset = result;
        renderPreview(result);
        showToast('素材生成成功！', 'success');
        loadHistory();
    } catch (error) {
        showToast('生成失败：' + error.message, 'error');
    } finally {
        state.isLoading = false;
        elements.generateBtn.classList.remove('loading');
    }
}

function renderPreview(asset) {
    elements.previewArea.innerHTML = `<img src="${asset.imageUrl}" alt="素材" class="preview-image">`;
    elements.previewArea.classList.add('has-image');

    document.getElementById('resultStyle').textContent = asset.styleName || '-';
    document.getElementById('resultLevel').textContent = '⭐'.repeat(asset.level || state.selectedLevel);
    document.getElementById('resultType').textContent = getTypeName(state.selectedType);

    elements.resultInfo.style.display = 'grid';
    elements.actionButtons.style.display = 'flex';
}

// ========================================
// 下载 & 复制
// ========================================
async function downloadAsset() {
    if (!state.currentAsset) { showToast('没有可下载的素材', 'warning'); return; }
    try {
        const res = await fetch(CONFIG.API_BASE_URL + '/download/' + state.currentAsset.id);
        const blob = await res.blob();
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url; a.download = `asset_${state.currentAsset.id}.png`;
        document.body.appendChild(a); a.click(); document.body.removeChild(a);
        URL.revokeObjectURL(url);
        showToast('下载成功！', 'success');
    } catch (e) { showToast('下载失败', 'error'); }
}

async function copyImageToClipboard() {
    if (!state.currentAsset) { showToast('没有可复制的素材', 'warning'); return; }
    try {
        const res = await fetch(state.currentAsset.imageUrl);
        const blob = await res.blob();
        await navigator.clipboard.write([new ClipboardItem({ 'image/png': blob })]);
        showToast('已复制到剪贴板', 'success');
    } catch (e) { showToast('复制失败', 'error'); }
}

// ========================================
// 历史记录
// ========================================
async function loadHistory() {
    try {
        const res = await fetchAPI(`/record/list?pageNum=${state.currentPage}&pageSize=${CONFIG.DEFAULT_PAGE_SIZE}`);
        renderHistory(res.records || res.list || res);
        state.totalPages = res.pages || res.totalPages || 1;
        updatePagination();
    } catch (e) { renderHistory(getMockHistory()); }
}

function renderHistory(records) {
    if (!records || records.length === 0) {
        elements.historyGrid.innerHTML = '<div class="history-empty"><p>暂无生成记录</p></div>';
        return;
    }

    elements.historyGrid.innerHTML = records.map(r => `
        <div class="history-card" data-id="${String(r.id)}">
            <img src="${r.imageUrl}" alt="${r.userPrompt}" class="history-card-image">
            <div class="history-card-info"><p class="history-card-prompt">${r.userPrompt}</p></div>
            <div class="history-card-level">Lv.${r.level}</div>
        </div>
    `).join('');

    elements.historyGrid.querySelectorAll('.history-card').forEach(card => {
        card.addEventListener('click', () => showAssetDetail(card.dataset.id));
    });
}

function updatePagination() {
    elements.currentPage.textContent = state.currentPage;
    elements.prevPage.disabled = state.currentPage <= 1;
    elements.nextPage.disabled = state.currentPage >= state.totalPages;
}

async function showAssetDetail(id) {
    const realId = String(id);
    try {
        const r = await fetchAPI(`/record/${String(realId)}`);
        elements.modalTitle.textContent = '素材详情';
        elements.modalBody.innerHTML = `
            <img src="${r.imageUrl}" alt="" class="modal-image">
            <div class="modal-info">
                <div class="modal-info-row"><span class="modal-info-label">描述：</span><span class="modal-info-value">${r.userPrompt}</span></div>
                <div class="modal-info-row"><span class="modal-info-label">风格：</span><span class="modal-info-value">${r.styleName }</span></div>
                <div class="modal-info-row"><span class="modal-info-label">等级：</span><span class="modal-info-value">${'⭐'.repeat(r.level)}</span></div>
                <div class="modal-info-row"><span class="modal-info-label">类型：</span><span class="modal-info-value">${getTypeName(r.assetType)}</span></div>
                <div class="modal-info-row"><span class="modal-info-label">时间：</span><span class="modal-info-value">${formatDate(r.createTime)}</span></div>
            </div>
            <div class="modal-actions">
                <button class="action-btn download-btn" onclick="downloadAssetById(${r.realId})">📥 下载 PNG</button>
            </div>
        `;
        openModal();
    } catch (e) { showToast('加载详情失败', 'error'); }
}

async function downloadAssetById(id) {
    const realId = String(id);
    try {
        const res = await fetch(CONFIG.API_BASE_URL + '/download/' + realId);
        const blob = await res.blob();
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url; a.download = `asset_${id}.png`;
        document.body.appendChild(a); a.click(); document.body.removeChild(a);
        URL.revokeObjectURL(url);
        showToast('下载成功！', 'success');
    } catch (e) { showToast('下载失败', 'error'); }
}

// ========================================
// 模态框
// ========================================
function openModal() { elements.modalOverlay.classList.add('active'); document.body.style.overflow = 'hidden'; }
function closeModal() { elements.modalOverlay.classList.remove('active'); document.body.style.overflow = ''; }

// ========================================
// 模拟数据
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

function getMockHistory() {
    return [
        { id: 1, userPrompt: '骑士', imageUrl: 'data:image/svg+xml,...', level: 3, assetType: 'character', createTime: new Date().toISOString() },
        { id: 2, userPrompt: '魔法', imageUrl: 'data:image/svg+xml,...', level: 4, assetType: 'character', createTime: new Date().toISOString() }
    ];
}

// ========================================
// 事件 & 初始化
// ========================================
function bindEvents() {
    elements.generateBtn.addEventListener('click', generateAsset);
    elements.downloadBtn.addEventListener('click', downloadAsset);
    elements.copyBtn.addEventListener('click', copyImageToClipboard);
    elements.refreshHistory.addEventListener('click', loadHistory);
    elements.prevPage.addEventListener('click', () => { if (state.currentPage > 1) { state.currentPage--; loadHistory(); } });
    elements.nextPage.addEventListener('click', () => { if (state.currentPage < state.totalPages) { state.currentPage++; loadHistory(); } });
    elements.modalClose.addEventListener('click', closeModal);
    elements.modalOverlay.addEventListener('click', (e) => { if (e.target === elements.modalOverlay) closeModal(); });
    document.addEventListener('keydown', e => { if (e.key === 'Escape') closeModal(); });
}

function init() {
    loadStyles(); // ✅ 只加载风格
    initTypeSelector();
    initLevelSelector();
    initPromptInput();
    bindEvents();
    loadHistory();
    console.log('✅ 前端已启动（无尺寸模块）');
}

document.addEventListener('DOMContentLoaded', init);