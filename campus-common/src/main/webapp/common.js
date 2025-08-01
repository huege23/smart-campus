document.write(`<style>
:root {
    --primary-color: #2c2c2c;
    /*--highlight-color: #f2c037;*/
    --dark-color: #1a1a1a;
    --light-color: #f9f9f9;
    --text-color: #1a1a1a;
    --text-light: #888888;
}

body {
    margin: 0;
    font-family: 'SimSun', '宋体', serif;
    /*color: var(--text-color);*/
    /*background-color: var(--light-color);*/
    -webkit-font-smoothing: antialiased;
}

* {
    box-sizing: border-box;
    transition: all 0.25s ease;
}

.el-container {
    height: 100vh;
}

/* 头部样式 */
.el-header {
    height: 64px !important;
    padding: 0 40px;
    background: #ffffff;
    box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
    z-index: 100;
    display: flex;
    align-items: center;
    justify-content: space-between;
}

.el-header h1 {
    margin: 0;
    font-size: 24px;
    font-weight: bold;
    color: var(--primary-color);
    font-family: 'SimSun', '宋体', serif;
}

.header-actions {
    display: flex;
    align-items: center;
    gap: 20px;
}

.el-link {
    font-weight: 500;
    font-size: 14px;
    color: var(--text-color);
}

.el-link:hover {
    color: var(--highlight-color);
}

/* 侧边栏样式 */
.el-aside {
    width: 220px !important;
    background: #ffffff;
    box-shadow: 1px 0 6px rgba(0, 0, 0, 0.04);
    border-right: 1px solid #e5e5e5;
}

.el-menu {
    border-right: none;
}

.el-submenu__title,
.el-menu-item {
    height: 48px;
    line-height: 48px;
    font-size: 15px;
    font-family: 'SimSun', serif;
}

.el-menu-item i,
.el-submenu__title i {
    margin-right: 8px;
    font-size: 18px;
    color: inherit;
}

.el-menu-item.is-active {
    background-color: #f2f2f2 !important;
    color: var(--primary-color) !important;
    font-weight: bold;
}

/* 主内容区 */
.el-main {
    padding-left: 20px;
    padding-top: 10px;
    /*background-color: var(--light-color);*/
    overflow: hidden;
}

/* 页脚 */
.el-footer {
    height: 35px !important;
    line-height: 40px;
    text-align: center;
    font-size: 13px;
    font-family: 'SimSun', serif;
    color: var(--text-light);
    background: #fff;
    border-top: 1px solid #e5e5e5;
}

/* 布局工具类 */
.flex {
    display: flex;
    align-items: center;
}
.flex-between {
    justify-content: space-between;
}
.flex-center {
    justify-content: center;
}
.gap-10 {
    gap: 10px;
}
.gap-20 {
    gap: 20px;
}

/* 响应式适配 */
@media (max-width: 768px) {
    .el-aside {
        width: 64px !important;
    }
    .el-submenu__title span,
    .el-menu-item span {
        display: none;
    }
}


/* 消息相关新增样式 */
.message-container {
    max-height: 60vh;
    overflow-y: auto;
}
.message-item {
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;
    transition: all 0.3s;
}
.message-item.read {
    opacity: 0.7;
    background-color: #f9f9f9;
}
.message-header {
    display: flex;
    align-items: center;
    margin-bottom: 8px;
}
.message-header h4 {
    margin: 0 10px 0 0;
    font-size: 15px;
    color: #333;
}
.message-time {
    margin-left: auto;
    font-size: 12px;
    color: #999;
}
.message-text {
    margin: 8px 0;
    color: #666;
    font-size: 14px;
    line-height: 1.5;
}
.message-actions {
    margin-top: 8px;
    text-align: right;
}
.message-bell {
    font-size: 18px;
    color: #606266;
    cursor: pointer;
    padding: 8px;
    border-radius: 50%;
}
.message-bell:hover {
    color: #409EFF;
    background-color: #f0f7ff;
}
/* 透明遮罩层（不显示黑色背景） */
.transparent-modal {
    background-color: transparent !important;
    pointer-events: auto;  /* 仍然阻止点击穿透 */
}
element.style {
    z-index: 10 !important;
}
.v-modal {
    position: fixed;
    left: 0;
    top: 0;
    width: 100%;
    height: 100%;
    /*opacity: .5;*/
    background: transparent;
}
/* 强制修改遮罩层和对话框的 z-index */
.v-modal {
    z-index: 10 !important;  /* 遮罩层 */
}

.el-dialog__wrapper {
    z-index: 11 !important;  /* 对话框（要比遮罩层高） */
}

/* 透明遮罩层 */
.custom-modal-class {
    background-color: transparent !important;
}

/* 如果需要完全禁用遮罩层的点击 */
.custom-modal-class {
    pointer-events: none !important;  /* 禁止点击遮罩层 */
}


.message-dialog {
    border-radius: 8px !important;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15) !important;
    background: #fff !important;
    width: 520px !important;
    display: flex;
    flex-direction: column;
    max-height: 80vh; /* 限制对话框最大高度 */
    overflow-y: auto;
}

.message-dialog .el-dialog__body {

    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0; /* 允许内容区域收缩 */
    overflow: hidden; /* 防止内容溢出 */
}

.message-dialog .el-dialog__title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
}

.message-dialog .el-dialog__body {
    padding: 0px;
    padding-left: 15px;
    padding-right: 15px;
    max-height: 60vh; /* 降低高度 */
    min-height: 200px; /* 保证最小高度 */
}


.message-dialog .el-tabs__header {
    margin: 0 0 10px 0;
}

.message-dialog .el-tabs__nav-wrap::after {
    height: 1px;
    background-color: #f0f0f0;
}

.message-dialog .el-tabs__item {
    padding: 0 15px;
    height: 36px;
    line-height: 36px;
    font-size: 14px;
}

.message-dialog .el-tabs__active-bar {
    height: 2px;
}

.message-dialog .el-dialog__footer {
    padding: 10px 20px;
    border-top: 1px solid #f0f0f0;
    text-align: center;
}

/* 消息列表优化 */
.message-container {
    flex: 1;
    overflow-y: auto;
    margin-bottom: 0px;
}
.pagination-wrapper {
    flex-shrink: 0;
    margin-top: 0px; /* 自动推到下方 */
    padding-top: 0px;
    border-top: 1px solid #f0f0f0;
}

.message-item {
    padding: 8px 15px;
    margin-bottom: 4px;
    height: 60px
    border-radius: 6px;
    background: #fff;
    border: 1px solid #f0f0f0; /* 统一边框 */
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
    transition: all 0.2s;
}

.message-item:hover {
    transform: translateY(-1px);
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.message-item.read {
    opacity: 0.9;
}

.message-item.unread {
    background: #f8fafc;
}

.message-header {
    display: flex;
    align-items: center;
    margin-bottom: 8px;
}

.message-header h4 {
    margin: 0 8px 0 10px;
    font-size: 14px;
    font-weight: 500;
    color: #333;
    flex: 1;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.message-header .el-tag {
    height: 20px;
    line-height: 18px;
    font-size: 11px;
    min-width: 40px;
    text-align: center;
}
.message-header .el-tag {
    flex-shrink: 0;
}

.message-time {
    font-size: 12px;
    color: #999;
    flex-shrink: 0;
    margin-left: 10px;
}

.message-text {
    margin: 8px 0;
    color: #666;
    font-size: 13px;
    line-height: 1.5;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.message-actions {
    margin-top: 8px;
    text-align: right;
}

/* 滚动条美化 */
.message-container::-webkit-scrollbar {
    width: 6px;
}

.message-container::-webkit-scrollbar-thumb {
    border-radius: 3px;
    background: rgba(0, 0, 0, 0.12);
}

.message-container::-webkit-scrollbar-track {
    background: rgba(0, 0, 0, 0.02);
}

/* 分页样式优化 */
.message-dialog .el-pagination {
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 0px;
}

.message-dialog .el-pagination button,
.message-dialog .el-pagination li {
    min-width: 28px;
    height: 28px;
    line-height: 28px;
    margin: 0 2px;
}

/* 按钮样式优化 */
.message-dialog .el-button {
    padding: 8px 15px;
    font-size: 10px;
    border-radius: 4px;
}

.message-dialog .el-pagination .btn-prev,
.message-dialog .el-pagination .btn-next,
.message-dialog .el-pagination .el-pager li {
    width: 32px;
    height: 32px;
    line-height: 32px;
    margin: 0 2px;
    display: inline-flex;
    justify-content: center;
    align-items: center;
}
.message-dialog .el-dialog__footer {
    padding: 10px 20px;
    border-top: 1px solid #f0f0f0;
    text-align: right;
}
/* 新增内容容器 */
.dialog-content-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0; /* 关键：允许内部滚动 */
    max-height: 700px;
}

/* 未读消息红点样式 */
.unread-dot {
    margin-left: 5px;
    vertical-align: middle;
}

/* 已读状态文字样式 */
.read-status {
    font-size: 12px;
    color: #999;
    margin-right: 10px;
}

.message-item.unread .message-header h4 {
    font-weight: bold;
    color: #333;
}

/* 响应式调整 */
@media (max-width: 800px) {
    .message-dialog {
        width: 90% !important;
    }
    
    .message-dialog .el-dialog__body {
        padding-left: 15px;
        padding-right: 15px;
    }
}



</style>`);

// admin-frame
Vue.component('admin-frame', {
    props: ['currentUser'],
    methods:{
        logout() {
            this.$emit('logout'); // 触发父组件的logout事件
        },
        handleLogout() {
            this.$confirm('确定要退出登录吗?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                // 调用父组件的logout方法
                this.$parent.logout();
            }).catch(() => {});
        }
    },
    template: `
    <el-container>
        <el-header>
            <div class="flex flex-between" style="width: 100%">
                <h1>智慧校园系统</h1>
                <div class="flex gap-20 header-actions">
                <span>欢迎，{{ currentUser ? currentUser.name : '未登录' }}</span>  <!-- 显示当前用户的姓名 -->                    
                <el-link :underline="false" @click="handleLogout">退出</el-link>  <!-- 添加退出功能 -->
                    <el-avatar 
                        size="small" 
                        :src="currentUser && currentUser.avatar ? currentUser.avatar.substr(6) : 'images/profile.png'" 
                        style="margin-left: 10px; cursor: pointer">
<!--                        @click="handleAvatarClick">-->
                    </el-avatar>
                </div>
            </div>
        </el-header>
        <el-container>
            <el-aside>
                <slot name="aside"></slot>
            </el-aside>
            <el-main>
                <slot></slot>
            </el-main>
        </el-container>
        <el-footer>
            © 2025 智慧校园系统 | 技术支持：校园信息中心
        </el-footer>
    </el-container>`
});







// user-frame
Vue.component('user-frame', {
    props: [ 'currentUser'],
    // props: [ 'currentUser', 'dialogVisible'],
    data() {
        return {
            activeMessageTab: 'all',
            currentPage: 1,
            pageSize: 3,
            unreadCount: 0,
            total: 0,
            dialogVisible: false,
            // messages: [
            //     {
            //         id: 1,
            //         title: '系统公告',
            //         content: '校园系统将于本周六进行维护升级',
            //         type: 0, // 0=公告
            //         read_flag: false,
            //         updated_at: '2025-07-21T10:00:00'
            //     },
            //     {
            //         id: 2,
            //         title: '您的报修已处理',
            //         content: '您提交的宿舍水管报修已完成维修',
            //         type: 1, // 1=通知
            //         read_flag: false,
            //         updated_at: '2025-07-21T10:05:00'
            //     }
            // ]
            messages: []
        }
    },
    computed: {
        filteredMessages() {
            return this.messages;
        },
        hasUnread() {
            return this.messages.some(m => !m.read_flag);
        }
    },
    methods: {
        openDialog() {
            this.fetchMessage();
            this.dialogVisible = true;
        },
        closeDialog() {
            this.dialogVisible = false;
        },
        logout() {
            this.$emit('logout'); // 触发父组件的logout事件
        },
        handleLogout() {
            this.$confirm('确定要退出登录吗?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                // 调用父组件的logout方法
                this.$parent.logout();
            }).catch(() => {});
        },
        // 标记单条消息为已读
        async markAsRead(messageId) {
            console.log('Message ID:', messageId);
            try {
                const response = await axios.post('user/messages/markMessageAsRead', null, {
                    params: { messageId: messageId }  // 发送参数作为查询字符串
                });

                if (response.data.code == 1) {  // 判断成功
                    // 处理返回的数据，更新UI
                    const message = this.messages.find(m => m.id == messageId);
                    if (message) {
                        message.read_flag = true;
                    }
                    this.unreadCount = Math.max(0, this.unreadCount - 1);
                    this.$message.success('消息已标记为已读');
                } else {
                    // 后端返回失败，提示错误信息
                    this.$message.error(response.data.message || '标记失败');
                }
            } catch (error) {
                console.error('标记消息为已读失败:', error);
                this.$message.error('操作失败，请重试');
            }
        },
        // 标记所有消息为已读
        async markAllAsRead() {
            try {
                // 获取未读消息的ID列表
                const unreadIds = this.messages
                    .filter(m => !m.read_flag)
                    .map(m => m.id);

                if (unreadIds.length === 0) {
                    this.$message.warning('没有未读消息');
                    return;
                }

                // 使用 data 传递请求体而不是 params
                const response = await axios.post('user/messages/markAllMessagesAsRead', {
                    messageIds: unreadIds  // 传递一个包含未读消息ID的数组
                });

                if (response.data.code == 1) {
                    // 更新所有消息状态
                    this.messages.forEach(m => {
                        if (!m.read_flag) {
                            m.read_flag = true;
                        }
                    });
                    // 更新未读计数
                    this.unreadCount = 0;
                    this.$message.success('所有消息已标记为已读');
                } else {
                    // 后端返回失败，提示错误信息
                    this.$message.error(response.data.message || '标记失败');
                }
            } catch (error) {
                console.error('标记所有消息为已读失败:', error);
                this.$message.error('操作失败，请重试');
            }
        },
        showDetail(message) {
            // 如果查看详情时消息未读，自动标记为已读
            if (!message.read_flag) {
                this.markAsRead(message.id);
            }
            // 这里可以添加显示详细内容的逻辑
            this.$message.info(`查看消息详情: ${message.title}`);
        },
        handleTabChange(tab) {
            // 根据选中的标签更新 currentPage 并设置 type
            this.currentPage = 1;
            let type = null;
            console.log("Tab clicked: ", tab.Name); // 确认 tabName
            if (tab.name === 'announcement') {
                type = 0;
            } else if (tab.name === 'notification') {
                type = 1;
             } else {
                type = null;
            }
            console.log("Setting type to: ", type); // 确认 type 值
            this.fetchMessage(type);
        },

        handlePageChange(page) {
            this.currentPage = page;
            this.fetchMessage();
        },
        fetchMessage(type = null) {
            console.log("fetchMessage called with type: ", type); // 打印 type，确保它被正确传递
            axios.get('user/messages/queryUserMessages', {
                params: {
                    page: this.currentPage,
                    pageSize: this.pageSize,
                    type: type,
                    title: "",
                }
            })
                .then(res => {
                    if (res.data) {
                        console.log(res.data);  // 打印返回的数据
                        this.messages = res.data.list || [];  // 获取消息数据
                        this.unreadCount = res.data.unreadCount || 0;  // 更新未读消息数
                        this.total = res.data.total || 0;  // 更新总消息数
                    }
                })
                .catch(error => {
                    console.error('获取消息数据失败:', error);
                });
        },
        // 获取未读消息数量
        fetchUnreadCount() {
            axios.get('user/messages/getUnreadCount')  // 调用 Servlet 的接口
                .then(res => {
                    if (res.data) {
                        this.unreadCount = res.data.unreadCount;  // 更新未读消息数量
                    }
                })
                .catch(error => {
                    console.error('获取未读消息数量失败:', error);
                });
        }

    },
    mounted() {
        // 组件加载时获取未读消息数量
        this.fetchUnreadCount();
    },
    template: `
    <el-container>
        <el-header>
            <div class="flex flex-between" style="width: 100%">
                <h1>智慧校园系统</h1>
                <div class="flex gap-20 header-actions">
                    <!-- 消息图标 -->
                <el-badge :value="unreadCount" v-if="unreadCount > 0">
                    <el-button icon="el-icon-bell" size="small" @click="openDialog" />
                </el-badge>
                <el-button v-else icon="el-icon-bell" size="small" @click="openDialog" />

                    <span>欢迎，{{ currentUser ? currentUser.name : '未登录' }}</span>  <!-- 显示当前用户的姓名 --> 
                    <el-link :underline="false" @click="handleLogout">退出</el-link>  <!-- 添加退出功能 -->

                    <el-avatar 
                        size="small" 
                        :src="currentUser && currentUser.avatar ? currentUser.avatar.substr(6) : 'images/profile.png'" 
                        style="margin-left: 10px; cursor: pointer">
                    </el-avatar>
                </div>
            </div>

            <!-- 弹出消息对话框 -->
               <el-dialog 
            title="我的消息" 
            :visible.sync="dialogVisible" 
            width="520px"
            top="5vh"
            :modal="true"
            :close-on-click-modal="false"
            custom-class="message-dialog">
            
            <div class="dialog-content-container">
                <el-tabs v-model="activeMessageTab" @tab-click="handleTabChange">
                    <el-tab-pane label="全部消息" name="all">
                        <message-list :messages="filteredMessages" @read="markAsRead" @detail="showDetail"/>
                    </el-tab-pane>
                    <el-tab-pane label="公告" name="announcement">
                        <message-list :messages="filteredMessages" @read="markAsRead" @detail="showDetail"/>
                    </el-tab-pane>
                    <el-tab-pane label="通知" name="notification">
                        <message-list :messages="filteredMessages" @read="markAsRead" @detail="showDetail"/>
                    </el-tab-pane>
                </el-tabs>
                
                <div class="pagination-wrapper">
                    <el-pagination
                        small
                        layout="prev, pager, next"
                        :total="total"
                        :page-size="pageSize"
                        :current-page="currentPage"
                        @current-change="handlePageChange">
                    </el-pagination>
                </div>
            </div>
            
            <div slot="footer" class="dialog-footer">
                <el-button @click="markAllAsRead" v-if="hasUnread" size="small">全部标为已读</el-button>
                <el-button @click="closeDialog" size="small" type="primary">关闭</el-button>
            </div>
        </el-dialog>
        </el-header>
        <el-container>
            <el-aside>
                <slot name="aside"></slot>
            </el-aside>
            <el-main>
                <slot></slot>
            </el-main>
        </el-container>
        <el-footer>
            © 2025 智慧校园系统 | 技术支持：校园信息中心
        </el-footer>
    </el-container>`
});

Vue.component('message-list', {
    props: ['messages'],
    template: `
       <div class="message-container">
            <template v-if="messages.length > 0">
                <div v-for="message in messages" :key="message.id" 
                     :class="['message-item', message.read_flag ? 'read' : 'unread']">
                    <div class="message-content">
                        <div class="message-header">
                            <el-badge is-dot v-if="!message.read_flag" class="unread-dot" style="margin-right: 12px !important;"></el-badge>
                            <el-tag size="mini" :type="message.type === 0 ? 'primary' : 'success'">
                                {{ message.type === 0 ? '公告' : '通知' }}
                            </el-tag>
                            <h4>
                                {{ message.title }}
                            </h4>
                            <span class="message-time">{{ formatTime(message.updated_at) }}</span>
                        </div>
                        <p class="message-text">{{ message.content }}</p>
                        <div class="message-actions">
                             <el-button size="mini" plain v-if="!message.read_flag" 
                                      @click="$emit('read', message.id)">
                                标为已读
                            </el-button>
                            <span v-else class="read-status">已读</span>
                            <el-button size="mini" type="text" 
                                      @click="$emit('detail', message)">
                                详情
                            </el-button>
                        </div>
                    </div>
                </div>
            </template>
            <el-empty v-else description="暂无消息" :image-size="80"></el-empty>
        </div>
    `,
    methods: {
        formatTime(time) {
            return dayjs(time).format('YYYY-MM-DD HH:mm');
        }
    }
});
