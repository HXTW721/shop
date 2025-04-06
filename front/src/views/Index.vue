<template>
  <div class="home">
    <el-container style="height: 100vh">
      <div class="menu-overlay" :class="{ active: isMenuOpen }" @click="closeMenu"></div>
      <el-aside :width="isCollapse ? '64px' : '220px'" :class="{ 'is-open': isMenuOpen }">
        <div class="logo-container">
          <transition name="fade">
            <h1 v-if="!isCollapse">智能体育系统</h1>
          </transition>
        </div>
        <el-menu
          :collapse="isCollapse"
          :unique-opened="true"
          :collapse-transition="false"
          class="sci-fi-menu"
        >
          <router-link to="/tchViews/stu">
            <el-menu-item index="1" v-show="tshow(identity)">
              <i class="el-icon-s-home"></i>
              <span slot="title">学生管理</span>
              <div class="menu-highlight"></div>
            </el-menu-item>
          </router-link>
          <router-link to="/tchViews/cur">
            <el-menu-item index="2" v-show="tshow(identity)">
              <i class="el-icon-video-camera"></i>
              <span slot="title">视频管理</span>
              <div class="menu-highlight"></div>
            </el-menu-item>
          </router-link>
          <router-link to="/tchViews/his">
            <el-menu-item index="3" v-show="tshow(identity)">
              <i class="el-icon-s-custom"></i>
              <span slot="title">历史成绩</span>
              <div class="menu-highlight"></div>
            </el-menu-item>
          </router-link>
          <router-link to="/tchViews/report">
            <el-menu-item index="4" v-show="tshow(identity)">
              <i class="el-icon-s-order"></i>
              <span slot="title">报告中心</span>
              <div class="menu-highlight"></div>
            </el-menu-item>
          </router-link>
          <router-link to="/tchViews/message">
            <el-menu-item index="5" v-show="tshow(identity)">
              <i class="el-icon-message"></i>
              <span slot="title">留言管理</span>
              <div class="menu-highlight"></div>
            </el-menu-item>
          </router-link>
          <router-link to="/stuViews/cur">
            <el-menu-item index="6" v-show="sshow(identity)">
              <i class="el-icon-video-camera"></i>
              <span slot="title">视频列表</span>
              <div class="menu-highlight"></div>
            </el-menu-item>
          </router-link>
          <router-link to="/stuViews/his">
            <el-menu-item index="7" v-show="sshow(identity)">
              <i class="el-icon-s-custom"></i>
              <span slot="title">历史成绩</span>
              <div class="menu-highlight"></div>
            </el-menu-item>
          </router-link>
          <router-link to="/stuViews/report">
            <el-menu-item index="8" v-show="sshow(identity)">
              <i class="el-icon-s-order"></i>
              <span slot="title">学生报告</span>
              <div class="menu-highlight"></div>
            </el-menu-item>
          </router-link>
          <router-link to="/stuViews/aiassistant">
            <el-menu-item index="9" v-show="sshow(identity)">
              <i class="el-icon-s-help"></i>
              <span slot="title">AI体育助手</span>
              <div class="menu-highlight"></div>
            </el-menu-item>
          </router-link>
          <router-link to="/stuViews/message">
            <el-menu-item index="10" v-show="sshow(identity)">
              <i class="el-icon-message"></i>
              <span slot="title">留言板</span>
              <div class="menu-highlight"></div>
            </el-menu-item>
          </router-link>
        </el-menu>
      </el-aside>

      <el-container>
        <el-header>
          <div class="header-content">
            <div class="switch-button" @click="toggleMenu">
              <i :class="isCollapse ? 'el-icon-s-unfold' : 'el-icon-s-fold'"></i>
            </div>
            <div class="right-menu">
              <div class="user-info">
                <span class="welcome">欢迎回来,</span>
                <span class="username">{{ user }}</span>
              </div>
              <el-dropdown trigger="click">
                <div class="avatar-container">
                  <i class="el-icon-user-solid"></i>
                </div>
                <el-dropdown-menu slot="dropdown" class="sci-fi-dropdown">
                  <el-dropdown-item @click.native="signout">
                    <i class="el-icon-switch-button"></i>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </div>
        </el-header>

        <el-main>
          <transition name="fade-transform" mode="out-in">
            <router-view />
          </transition>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  data() {
    return {
      isCollapse: false,
      user: '',
      identity: '',
      isMenuOpen: false,
    }
  },
  methods: {
    toggleMenu() {
      // 检查是否为移动端
      const isMobile = window.innerWidth <= 768;
      
      if (isMobile) {
        // 移动端：控制菜单的显示/隐藏状态
        this.isMenuOpen = !this.isMenuOpen;
        if (this.isMenuOpen) {
          // 当显示菜单时，确保展开
          this.isCollapse = false;
          // 添加防止背景滚动
          document.body.style.overflow = 'hidden';
        } else {
          // 恢复背景滚动
          document.body.style.overflow = '';
        }
      } else {
        // 桌面端：控制菜单折叠/展开
        this.isCollapse = !this.isCollapse;
      }
    },
    signout() {
      window.sessionStorage.clear()
      this.$router.push('/login')
    },
    tshow(identity) {
      return identity === '教师'
    },
    sshow(identity) {
      return identity === '学生'
    },
    closeMenu() {
      this.isMenuOpen = false;
      document.body.style.overflow = '';
    },
  },
  created() {
    const token = JSON.parse(window.sessionStorage.getItem('token'))
    if (token) {
      this.user = token[0].name
      this.identity = token[0].identity
    }
  },
}
</script>

<style lang="scss" scoped>
.home {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #0f2027 0%, #203a43 50%, #2c5364 100%);

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background:
      radial-gradient(circle at 20% 30%, rgba(76, 182, 172, 0.1) 0%, transparent 50%),
      radial-gradient(circle at 80% 70%, rgba(76, 182, 172, 0.1) 0%, transparent 50%);
    animation: float 15s ease-in-out infinite alternate;
    z-index: 0;
  }
}

@keyframes float {
  0% { transform: translate(0, 0); }
  50% { transform: translate(-50px, -30px); }
  100% { transform: translate(50px, 30px); }
}

.el-aside {
  position: relative;
  background: rgba(16, 28, 40, 0.8);
  box-shadow: 3px 0 15px rgba(0, 0, 0, 0.3);
  z-index: 1;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(76, 182, 172, 0.5), transparent);
    animation: shine 3s infinite;
  }
}

@keyframes shine {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 60px;
  padding: 0 20px;
  overflow: hidden;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);

  h1 {
    color: #4db6ac;
    font-size: 18px;
    white-space: nowrap;
    text-shadow: 0 0 10px rgba(76, 182, 172, 0.5);
    margin: 0;
  }
}

.sci-fi-menu {
  background: transparent !important;
  border-right: none !important;
  padding: 10px 0;

  .el-menu-item {
    position: relative;
    height: 50px;
    line-height: 50px;
    margin: 5px 10px;
    border-radius: 6px;
    color: #aeb4b9;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    overflow: hidden;
    background: rgba(255, 255, 255, 0.05) !important;

    i {
      color: #4db6ac;
      transition: all 0.3s;
    }

    &:hover {
      background: rgba(76, 182, 172, 0.15) !important;
      transform: translateX(5px);
      color: #fff;

      i {
        transform: scale(1.2);
      }

      .menu-highlight {
        opacity: 1;
      }
    }

    &.is-active {
      background: linear-gradient(135deg, rgba(76, 182, 172, 0.8) 0%, rgba(53, 127, 138, 0.8) 100%) !important;
      color: #fff !important;
      box-shadow: 0 4px 15px rgba(76, 182, 172, 0.4);

      i {
        color: #fff;
      }
    }
  }
}

.menu-highlight {
  position: absolute;
  top: 0;
  left: 0;
  width: 3px;
  height: 100%;
  background: linear-gradient(to bottom, #4db6ac, #2c5364);
  opacity: 0;
  transition: opacity 0.3s;
}

.el-header {
  height: 60px !important;
  padding: 0 !important;
  background: rgba(255, 255, 255, 0.08);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  z-index: 2;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 20px;
}

.switch-button {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s;
  color: #4db6ac;

  i {
    font-size: 20px;
  }

  &:hover {
    background: rgba(76, 182, 172, 0.1);
    transform: rotate(90deg);
  }
}

.right-menu {
  display: flex;
  align-items: center;
  height: 100%;

  .user-info {
    display: flex;
    flex-direction: column;
    margin-right: 15px;
    text-align: right;

    .welcome {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.6);
    }

    .username {
      font-size: 14px;
      font-weight: bold;
      color: #fff;
    }
  }
}

.avatar-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(76, 182, 172, 0.2);
  color: #4db6ac;
  cursor: pointer;
  transition: all 0.3s;

  i {
    font-size: 18px;
  }

  &:hover {
    background: rgba(76, 182, 172, 0.4);
    transform: scale(1.1);
  }
}

.sci-fi-dropdown {
  background: rgba(26, 42, 58, 0.95) !important;
  border: 1px solid rgba(76, 182, 172, 0.3) !important;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3) !important;

  .el-dropdown-menu__item {
    color: #aeb4b9 !important;
    transition: all 0.3s;

    i {
      margin-right: 8px;
      color: #4db6ac;
    }

    &:hover {
      background: rgba(76, 182, 172, 0.15) !important;
      color: #fff !important;
    }
  }
}

.el-main {
  position: relative;
  background: rgba(10, 20, 30, 0.7);
  box-shadow: inset 0 0 30px rgba(0, 0, 0, 0.3);
  border-radius: 8px;
  margin: 16px;
  padding: 24px;
  overflow: auto;
}

/* 过渡动画 */
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.3s;
}

.fade-transform-enter {
  opacity: 0;
  transform: translateY(-20px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateY(20px);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter,
.fade-leave-to {
  opacity: 0;
}

/* 响应式调整 */
@media screen and (max-width: 768px) {
  .el-aside {
    position: fixed;
    left: 0;
    top: 0;
    height: 100%;
    z-index: 999;
    transform: translateX(-100%);
    transition: transform 0.3s ease;
    
    &.shown {
      transform: translateX(0);
    }
  }
  
  .el-aside.is-open {
    transform: translateX(0);
    width: 220px !important;
  }

  .el-main {
    margin: 16px 8px;
    padding: 16px 12px;
  }
  
  .header-content {
    padding: 0 10px;
  }
  
  .user-info {
    display: none !important;
  }
  
  .menu-overlay {
    display: block;
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
    z-index: 998;
    opacity: 0;
    visibility: hidden;
    transition: all 0.3s;
    
    &.active {
      opacity: 1;
      visibility: visible;
    }
  }
  
  .switch-button {
    z-index: 1000;
  }
}
</style>