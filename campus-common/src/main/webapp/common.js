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
    height: 40px !important;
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
    // props: [ 'currentUser', 'unreadCount', 'dialogVisible'],
    props: [ 'currentUser', 'dialogVisible'],
    methods: {
        openDialog() {
            this.$emit('update:dialogVisible', true);
        },
        closeDialog() {
            this.$emit('update:dialogVisible', false);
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
                    <!-- 消息图标 -->
                    
<!--                    <el-badge :value="unreadCount" class="item" v-if="unreadCount > 0">-->
<!--                    <el-badge class="item">-->
<!--                        <el-button icon="el-icon-bell" size="mini" @click="dialogVisible = true"></el-button>-->
<!--                    </el-badge>-->
<!--                    <el-button icon="el-icon-bell" size="mini" v-else @click="dialogVisible = true"></el-button>-->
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
            <el-dialog title="我的消息" :visible.sync="dialogVisible" width="50%" :modal="false">
<!--                <p>你有 {{ unreadCount }} 条未读消息</p>-->
                <span slot="footer">
                    <el-button @click="dialogVisible = false">关闭</el-button>
                </span>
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
