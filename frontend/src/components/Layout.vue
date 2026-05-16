<template>
  <el-container style="height: 100vh">
    <el-aside :width="isCollapse ? '64px' : '220px'" style="transition: width 0.3s; background-color: #304156">
      <div style="height: 60px; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 18px; font-weight: bold; white-space: nowrap; overflow: hidden">
        <span v-if="!isCollapse">排班管理系统</span>
        <span v-else>排</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        router
      >
        <el-menu-item index="/">
          <el-icon><Odometer /></el-icon>
          <template #title>工作台</template>
        </el-menu-item>

        <template v-if="authStore.isAdmin">
          <el-menu-item index="/organizations">
            <el-icon><OfficeBuilding /></el-icon>
            <template #title>组织管理</template>
          </el-menu-item>
          <el-menu-item index="/departments">
            <el-icon><Grid /></el-icon>
            <template #title>部门管理</template>
          </el-menu-item>
          <el-menu-item index="/positions">
            <el-icon><Postcard /></el-icon>
            <template #title>岗位管理</template>
          </el-menu-item>
          <el-menu-item index="/employees">
            <el-icon><User /></el-icon>
            <template #title>员工管理</template>
          </el-menu-item>
          <el-menu-item index="/shift-templates">
            <el-icon><Clock /></el-icon>
            <template #title>班次管理</template>
          </el-menu-item>
          <el-menu-item index="/schedule-generate">
            <el-icon><MagicStick /></el-icon>
            <template #title>AI排班</template>
          </el-menu-item>
          <el-menu-item index="/manual-schedule">
            <el-icon><EditPen /></el-icon>
            <template #title>手动排班</template>
          </el-menu-item>
          <el-menu-item index="/schedule-versions">
            <el-icon><Document /></el-icon>
            <template #title>排班版本</template>
          </el-menu-item>
          <el-menu-item index="/leave-requests">
            <el-icon><Calendar /></el-icon>
            <template #title>请假审批</template>
          </el-menu-item>
          <el-menu-item index="/reports">
            <el-icon><DataAnalysis /></el-icon>
            <template #title>统计报表</template>
          </el-menu-item>
        </template>

        <template v-else>
          <el-menu-item index="/my-schedule">
            <el-icon><Clock /></el-icon>
            <template #title>我的排班</template>
          </el-menu-item>
          <el-menu-item index="/my-leaves">
            <el-icon><Calendar /></el-icon>
            <template #title>我的请假</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #e6e6e6; padding: 0 20px">
        <div style="display: flex; align-items: center">
          <el-icon style="font-size: 20px; cursor: pointer" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
        </div>
        <div style="display: flex; align-items: center; gap: 16px">
          <span style="color: #606266; font-size: 14px">{{ authStore.user?.username }}</span>
          <el-tag :type="authStore.isAdmin ? 'danger' : 'info'" size="small">{{ authStore.isAdmin ? '管理员' : '员工' }}</el-tag>
          <el-button type="danger" text @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main style="background-color: #f0f2f5; padding: 20px">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const isCollapse = ref(false)

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>
