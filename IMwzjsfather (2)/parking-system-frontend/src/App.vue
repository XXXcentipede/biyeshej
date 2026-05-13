<template>
  <div class="app-container">
    <router-view v-slot="{ Component }">
      <transition name="fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<script setup>
/**
 * 应用根组件
 * 作用：这是分布式停车管理系统前端应用的根组件，作为整个应用的容器，负责承载所有页面组件，实现页面的动态切换和过渡效果。
 * 核心技术：基于Vue 3框架，使用Composition API（<script setup>）编写，集成Vue Router的router-view组件，使用Vue的transition组件实现页面切换过渡效果。
 * 结构设计：采用简洁的结构设计，包含一个根容器div，内部使用router-view作为路由出口，并结合transition组件实现页面切换的淡入淡出效果。使用Vue 3的动态组件语法<component :is="Component">来渲染当前路由对应的组件。
 * 系统作用：作为前端应用的根组件，App.vue是所有页面组件的父容器，负责管理页面的整体布局和页面间的切换过渡。它将Vue Router的路由管理与Vue的组件系统结合起来，实现了单页应用的核心功能。所有页面组件都是通过这个根组件渲染出来的，它是整个前端应用的基础架构。
 */
// App.vue是应用的根组件，作为路由出口容器
// 所有页面组件将通过router-view渲染到这里
// 使用了Vue 3的<component :is="Component">动态组件和transition过渡效果
</script>

<style scoped>
.app-container {
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
