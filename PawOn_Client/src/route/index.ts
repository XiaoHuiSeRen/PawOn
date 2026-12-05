import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/',
            name: 'index',
            component: () => import('@/route/pages/Client/MainContent.vue')
        },
        {
            path: '/species',
            name: 'species',
            component: () => import('@/route/pages/Client/CatAndDogSpecies.vue')
        },
        {
            path: '/encyclopedia',
            name: 'encyclopedia',
            component: () => import('@/route/pages/Client/Encyclopedia.vue')
        },
        {
            path: '/aid',
            name: 'aid',
            component: () => import('@/route/pages/Client/Aid.vue')
        },
        {
            path: '/adoption',
            name: 'adoption',
            children: [
                {
                    path: 'process',
                    name: 'process',
                    component: () => import('@/route/pages/Client/Adoption/AdoptionProcess.vue')
                },
                {
                    path: 'offline',
                    name: 'offline',
                    component: () => import('@/route/pages/Client/Adoption/OfflineAdoption.vue')
                }
            ]
        },
        {
            path: '/join',
            name: 'join',
            children: [
                {
                    path: 'volunteer',
                    name: 'volunteer',
                    component: () => import('@/route/pages/Client/JoinUs/Volunteer.vue')
                },
                {
                    path: 'rescue',
                    name: 'rescue',
                    component: () => import('@/route/pages/Client/JoinUs/RescueStation.vue')
                },
                {
                    path: 'sponsor',
                    name: 'sponsor',
                    component: () => import('@/route/pages/Client/JoinUs/Sponsor.vue')
                }
            ]
        },
        {
            path: '/donate',
            name: 'donate',
            component: () => import('@/route/pages/Client/Donate.vue')
        },
        {
            path: '/profile',
            name: 'personCenter',
            component: () => import('@/route/pages/Client/PersonCenter.vue')
        },

        // ==================== 志愿者端（独立布局） ====================
        {
            path: '/volunteer',
            name: 'VolunteerLayout',
            component: () => import('@/route/pages/Client/Volunteer/VolunteerLayout.vue'),
            redirect: '/volunteer/hall',
            meta: { HideNavigation: true },
            children: [
                {
                    path: 'hall',
                    name: 'VolunteerHall',
                    component: () => import('@/route/pages/Client/Volunteer/VolunteerHall.vue'),
                    meta: { title: '接单大厅' }
                },
                {
                    path: 'tasks',
                    name: 'VolunteerTasks',
                    component: () => import('@/route/pages/Client/Volunteer/VolunteerTasks.vue'),
                    meta: { title: '我的任务' }
                },
                {
                    path: 'profile',
                    name: 'VolunteerProfile',
                    component: () => import('@/route/pages/Client/Volunteer/VolunteerProfile.vue'),
                    meta: { title: '个人中心' }
                },
                {
                    path: 'task/:id',
                    name: 'task',
                    component: () => import('@/route/pages/Client/Volunteer/VolunteerTaskDetail.vue'),
                    meta: { title: '任务详情' }
                },
            ]
        },

        // ==================== 志愿者端登录（独立页面） ====================
        {
            path: '/volunteer/login',
            name: 'VolunteerLogin',
            meta: { HideNavigation: true },
            component: () => import('@/route/pages/Client/Volunteer/VolunteerLogin.vue')
        },

        // ==================== 登录页（独立，不套布局） ====================
        {
            path: '/admin/login',
            name: 'login',
            meta: { HideNavigation: true },
            component: () => import('@/route/pages/Admin/Login.vue')
        },

        // ==================== 平台管理端（套 AdminLayout） ====================
        {
            path: '/admin/platform',
            component: () => import('@/route/pages/Admin/PlatForm/AdminLayout.vue'),
            redirect: '/admin/platform/dashboard',
            meta: { HideNavigation: true },
            children: [
                {
                    path: 'dashboard',
                    name: 'dashboard_platform',
                    component: () => import('@/route/pages/Admin/PlatForm/Dashboard.vue')
                },
                {
                    path: 'animals',
                    name: 'animals',
                    component: () => import('@/route/pages/Admin/PlatForm/AnimalOverview.vue')
                },
                {
                    path: 'stations',
                    name: 'stations',
                    component: () => import('@/route/pages/Admin/PlatForm/RescueStationManagement.vue')
                },
                {
                    path: 'users',
                    name: 'users',
                    component: () => import('@/route/pages/Admin/PlatForm/UserManagement.vue')
                },
                {
                    path: 'adoption',
                    name: 'adoption_platform',
                    component: () => import('@/route/pages/Admin/PlatForm/AdoptionApplicationReview.vue')
                },
                {
                    path: 'station',
                    name: 'station',
                    component: () => import('@/route/pages/Admin/PlatForm/StationApplicationReview.vue')
                },
                {
                    path: 'donation',
                    name: 'donation',
                    component: () => import('@/route/pages/Admin/PlatForm/DonationRecord.vue')
                },
                {
                    path: 'commissions',
                    name: 'commissions',
                    component: () => import('@/route/pages/Admin/PlatForm/Commissions.vue')
                },
                {
                    path: 'volunteers',
                    name: 'volunteers',
                    component: () => import('@/route/pages/Admin/PlatForm/VolunteersManagement.vue')
                },
                {
                    path: 'volunteerApply',
                    name: 'volunteerApply',
                    component: () => import('@/route/pages/Admin/PlatForm/VolunteerApply.vue')
                },
                {
                    path: 'aids',
                    name: 'aids',
                    component: () => import('@/route/pages/Admin/PlatForm/AidReportManager.vue')
                },
            ]
        },

        {
            path: '/admin/station',
            component: () => import('@/route/pages/Admin/Station/StationLayout.vue'),
            redirect: '/admin/station/dashboard',
            meta: { HideNavigation: true },
            children: [
                {
                    path: 'dashboard',
                    name: 'dashboard_station',
                    component: () => import('@/route/pages/Admin/Station/StationDashboard.vue')
                },
                {
                    path: 'animals',
                    name: 'animals_station',
                    component: () => import('@/route/pages/Admin/Station/AnimalManagement.vue')
                },
                {
                    path: 'adoptions',
                    name: 'adoption_station',
                    component: () => import('@/route/pages/Admin/Station/AdoptionApplicationReview.vue')
                },
                {
                    path: 'donations',
                    name: 'donation_station',
                    component: () => import('@/route/pages/Admin/Station/DonationRecord.vue')
                },
                {
                    path: 'commissions',
                    name: 'commissions_station',
                    component: () => import('@/route/pages/Admin/Station/Commissions.vue')
                },

            ]
        },

        // ==================== 404 ====================
        {
            path: '/:pathMatch(.*)*',
            redirect: '/'
        }
    ]
})

// ==================== 全局路由守卫：校验志愿者端登录态 ====================
router.beforeEach((to, from, next) => {
    const isVolunteerRoute = to.path.startsWith('/volunteer')
    const isLoginPage = to.path === '/volunteer/login'

    // 如果是志愿者路由且不是登录页，检查是否有 token
    if (isVolunteerRoute && !isLoginPage) {
        const token = localStorage.getItem('volunteer_token')
        if (!token) {
            next('/volunteer/login')
            return
        }
    }

    // 如果已登录，访问登录页则重定向到大厅
    if (isLoginPage && localStorage.getItem('volunteer_token')) {
        next('/volunteer/hall')
        return
    }

    next()
})

export default router