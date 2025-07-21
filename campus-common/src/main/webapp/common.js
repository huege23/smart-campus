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
    /*overflow: auto;*/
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
/* 在 common.js 的样式部分添加 */
.el-dialog__wrapper {
  z-index: 2000 !important;
}

.v-modal {
  z-index: 1999 !important;
}
</style>`);



// Vue.component('myFrame', {
//     template: `
//     <el-container>
//             <el-header>
//                 <div class="flex flex-between" style="width: 100%">
//                     <h1>智慧校园系统</h1>
//                     <div class="flex gap-20">
//                         <el-link :underline="false">登录</el-link>
//                         <el-link :underline="false">注册</el-link>
//                         <el-avatar
//                             size="small"
//                             src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"
//                             style="margin-left: 10px; cursor: pointer">
//                         </el-avatar>
//                     </div>
//                 </div>
//             </el-header>
//             <el-container>
//                 <el-aside>
//                     <slot name="aside"></slot>
//                 </el-aside>
//                 <el-main>
//                     <slot></slot>
//                 </el-main>
//             </el-container>
//             <el-footer>
//                 © 2025 智慧校园系统 | 技术支持：校园信息中心
//             </el-footer>
//         </el-container>`
// });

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
                        src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"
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
    props: [ 'currentUser', 'unreadCount', 'dialogVisible', 'messages'],
    // props: [ 'currentUser', 'dialogVisible'],
    data() {
        return {
            activeMessageTab: 'all',
            currentPage: 1,
            pageSize: 5,
            totalMessages: 0
        }
    },
    computed: {
        filteredMessages() {
            let filtered = this.messages;

            switch(this.activeMessageTab) {
                case 'announcement':
                    filtered = filtered.filter(m => m.type === 0);
                    break;
                case 'notification':
                    filtered = filtered.filter(m => m.type === 1);
                    break;
                case 'unread':
                    filtered = filtered.filter(m => !m.read_flag);
                    break;
            }

            const start = (this.currentPage - 1) * this.pageSize;
            return filtered.slice(start, start + this.pageSize);
        },
        hasUnread() {
            return this.messages.some(m => !m.read_flag);
        }
    },
    methods: {
        openDialog() {
            this.$emit('update:dialogVisible', true);
        },
        closeDialog() {
            this.$emit('update:dialogVisible', false);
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
        markAsRead(messageId) {
            this.$emit('mark-as-read', messageId);
        },
        markAllAsRead() {
            this.$emit('mark-all-read');
        },
        showDetail(message) {
            this.$emit('show-detail', message);
        },
        handleTabChange() {
            this.currentPage = 1;
        },
        handlePageChange(page) {
            this.currentPage = page;
        }
    },
    template: `
    <el-container>
        <el-header>
            <div class="flex flex-between" style="width: 100%">
                <h1>智慧校园系统</h1>
                <div class="flex gap-20 header-actions">
                    <!-- 消息图标 -->
                <el-badge :value="unreadCount" v-if="unreadCount > 0">
                    <el-button icon="el-icon-bell" size="small" @click="dialogVisible = true" />
                </el-badge>
                <el-button v-else icon="el-icon-bell" size="small" @click="dialogVisible = true" />

                    <span>欢迎，{{ currentUser ? currentUser.name : '未登录' }}</span>  <!-- 显示当前用户的姓名 --> 
                    <el-link :underline="false" @click="handleLogout">退出</el-link>  <!-- 添加退出功能 -->

                    <el-avatar 
                        size="small" 
                        src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"
                        style="margin-left: 10px; cursor: pointer">
                    </el-avatar>
                </div>
            </div>

            <!-- 弹出消息对话框 -->
        <el-dialog title="我的消息" :visible.sync="dialogVisible" width="55%" top="5vh" :modal="false">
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
                <el-tab-pane label="未读消息" name="unread">
                    <message-list :messages="filteredMessages" @read="markAsRead" @detail="showDetail"/>
                </el-tab-pane>
            </el-tabs>
            
            <el-pagination
                small
                layout="prev, pager, next"
                :total="totalMessages"
                :page-size="pageSize"
                :current-page="currentPage"
                @current-change="handlePageChange"
                style="margin-top: 15px; text-align: center;">
            </el-pagination>
            
            <div slot="footer">
                <el-button @click="markAllAsRead" v-if="hasUnread">全部标为已读</el-button>
                <el-button @click="dialogVisible = false">关闭</el-button>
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
        <el-list v-if="messages.length > 0" class="message-container">
            <el-list-item v-for="message in messages" :key="message.id" 
                         :class="['message-item', {read: message.read_flag}]">
                <div class="message-content">
                    <div class="message-header">
                        <el-tag size="mini" :type="message.type === 0 ? 'primary' : 'success'">
                            {{ message.type === 0 ? '公告' : '通知' }}
                        </el-tag>
                        <h4>{{ message.title }}</h4>
                        <span class="message-time">{{ formatTime(message.updated_at) }}</span>
                    </div>
                    <p class="message-text">{{ message.content }}</p>
                    <div class="message-actions">
                        <el-button size="mini" v-if="!message.read_flag" 
                                  @click="$emit('read', message.id)">
                            标为已读
                        </el-button>
                        <el-button size="mini" type="text" 
                                  @click="$emit('detail', message)">
                            查看详情
                        </el-button>
                    </div>
                </div>
            </el-list-item>
        </el-list>
        <el-empty v-else description="暂无消息"></el-empty>
    `,
    methods: {
        formatTime(time) {
            return dayjs(time).format('YYYY-MM-DD HH:mm');
        }
    }
});
