<template>
  <div class="fade-in" v-loading="loading">

    <!-- 空状态：API 返回 404 时引导用户填写 -->
    <div v-if="!loading && isEmpty" class="empty-profile-state">
      <div class="card" style="text-align:center; padding: 64px 32px;">
        <el-icon size="72" color="#d1d5db"><User /></el-icon>
        <h2 style="margin: 24px 0 12px; font-size: 20px; color: #1a1a2e;">还没有个人资料</h2>
        <p style="color: #6b7280; margin-bottom: 32px; font-size: 14px;">
          完善个人资料，让同事更好地了解你
        </p>
        <el-button type="primary" size="large" @click="openBasicEdit">
          <el-icon style="margin-right:6px"><Edit /></el-icon>
          立即填写
        </el-button>
      </div>
    </div>

    <!-- 正常展示 -->
    <template v-else-if="!loading && profile">

      <!-- Hero 区域 -->
      <div class="hero-card">
        <div class="hero-avatar">{{ avatarInitial }}</div>
        <div class="hero-info">
          <h1 class="hero-name">{{ profile.name }}</h1>
          <div class="hero-meta">
            <span>{{ profile.position }}</span>
            <span class="hero-sep">·</span>
            <span>{{ profile.department }}</span>
            <span class="hero-sep">·</span>
            <span>{{ profile.company }}</span>
          </div>
          <div v-if="profile.bio" class="hero-bio">{{ profile.bio }}</div>
        </div>
        <div class="hero-actions">
          <el-button type="primary" plain @click="openBasicEdit">
            <el-icon style="margin-right:6px"><Edit /></el-icon>
            编辑资料
          </el-button>
        </div>
      </div>

      <!-- 内容网格 -->
      <div class="profile-grid">

        <!-- 基本信息卡片 -->
        <div class="card">
          <div class="card-header">
            <span class="card-title">基本信息</span>
          </div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-icon"><el-icon><Cake /></el-icon></span>
              <div>
                <div class="info-label">年龄</div>
                <div class="info-value">{{ ageText }}</div>
              </div>
            </div>
            <div class="info-item">
              <span class="info-icon"><el-icon><Calendar /></el-icon></span>
              <div>
                <div class="info-label">入社日</div>
                <div class="info-value">{{ profile.joinDate || '—' }}</div>
              </div>
            </div>
            <div class="info-item">
              <span class="info-icon"><el-icon><Location /></el-icon></span>
              <div>
                <div class="info-label">国籍</div>
                <div class="info-value">{{ profile.nationality || '—' }}</div>
              </div>
            </div>
            <div class="info-item">
              <span class="info-icon"><el-icon><Avatar /></el-icon></span>
              <div>
                <div class="info-label">性别</div>
                <div class="info-value">{{ genderText }}</div>
              </div>
            </div>
            <div class="info-item info-item-wide">
              <span class="info-icon"><el-icon><Message /></el-icon></span>
              <div>
                <div class="info-label">邮箱</div>
                <div class="info-value">{{ profile.email || '—' }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 技术栈卡片 -->
        <div class="card">
          <div class="card-header">
            <span class="card-title">技术栈</span>
            <el-button type="primary" text @click="openSkillAdd">
              <el-icon><Plus /></el-icon> 添加
            </el-button>
          </div>
          <div v-if="!profile.skills || profile.skills.length === 0" class="section-empty">
            暂无技术栈，点击右上角添加
          </div>
          <div v-else class="skills-wrap">
            <el-tag
              v-for="skill in profile.skills"
              :key="skill.id"
              closable
              :type="skillTagType(skill.level)"
              effect="light"
              class="skill-tag"
              @close="handleDeleteSkill(skill.id)"
            >
              {{ skill.skillName }}
              <span class="skill-level">{{ levelLabel(skill.level) }}</span>
            </el-tag>
          </div>
        </div>

        <!-- 参与项目卡片 -->
        <div class="card card-full">
          <div class="card-header">
            <span class="card-title">参与项目</span>
            <el-button type="primary" text @click="openProjectAdd">
              <el-icon><Plus /></el-icon> 添加
            </el-button>
          </div>
          <div v-if="!profile.projects || profile.projects.length === 0" class="section-empty">
            暂无项目记录，点击右上角添加
          </div>
          <div v-else class="timeline">
            <div v-for="proj in profile.projects" :key="proj.id" class="timeline-item">
              <div class="timeline-dot"></div>
              <div class="timeline-content">
                <div class="timeline-header">
                  <span class="timeline-title">{{ proj.name }}</span>
                  <span class="timeline-role">{{ proj.role }}</span>
                  <el-button
                    type="danger"
                    text
                    size="small"
                    style="margin-left:auto"
                    @click="handleDeleteProject(proj.id)"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
                <div class="timeline-date">
                  {{ proj.startDate }} ~ {{ proj.endDate || '至今' }}
                </div>
                <div v-if="proj.description" class="timeline-desc">{{ proj.description }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 资格证书卡片 -->
        <div class="card card-full">
          <div class="card-header">
            <span class="card-title">资格证书</span>
            <el-button type="primary" text @click="openCertAdd">
              <el-icon><Plus /></el-icon> 添加
            </el-button>
          </div>
          <div v-if="!profile.certifications || profile.certifications.length === 0" class="section-empty">
            暂无证书，点击右上角添加
          </div>
          <div v-else class="cert-grid">
            <div v-for="cert in profile.certifications" :key="cert.id" class="cert-card">
              <div class="cert-top">
                <el-icon class="cert-icon" size="28" color="#1a56db"><Ticket /></el-icon>
                <el-button
                  type="danger"
                  text
                  size="small"
                  class="cert-del"
                  @click="handleDeleteCert(cert.id)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
              <div class="cert-name">{{ cert.name }}</div>
              <div class="cert-issuer">{{ cert.issuer }}</div>
              <div class="cert-dates">
                <span>获取：{{ cert.issueDate }}</span>
                <span>有效期：{{ cert.expireDate || '长期有效' }}</span>
              </div>
            </div>
          </div>
        </div>

      </div>
    </template>

    <!-- 编辑基本信息对话框 -->
    <el-dialog v-model="basicDialogVisible" title="编辑基本信息" width="520px" destroy-on-close>
      <el-form :model="basicForm" label-position="top" ref="basicFormRef">
        <el-form-item label="生日">
          <el-date-picker
            v-model="basicForm.birthday"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="选择生日"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="入社日">
          <el-date-picker
            v-model="basicForm.joinDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="选择入社日"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="国籍">
          <el-input v-model="basicForm.nationality" placeholder="请输入国籍" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="basicForm.gender" placeholder="选择性别" style="width:100%">
            <el-option label="男性" value="male" />
            <el-option label="女性" value="female" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="个人简介">
          <el-input
            v-model="basicForm.bio"
            type="textarea"
            :rows="3"
            placeholder="简单介绍一下自己..."
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="basicDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSaveBasic">保存</el-button>
      </template>
    </el-dialog>

    <!-- 添加技术栈对话框 -->
    <el-dialog v-model="skillDialogVisible" title="添加技术" width="400px" destroy-on-close>
      <el-form :model="skillForm" :rules="skillRules" ref="skillFormRef" label-position="top">
        <el-form-item label="技术名称" prop="skillName">
          <el-input v-model="skillForm.skillName" placeholder="如：Java、Vue.js、Docker" />
        </el-form-item>
        <el-form-item label="熟练程度" prop="level">
          <el-select v-model="skillForm.level" placeholder="选择熟练程度" style="width:100%">
            <el-option label="入门 (Beginner)" value="beginner" />
            <el-option label="中级 (Intermediate)" value="intermediate" />
            <el-option label="高级 (Advanced)" value="advanced" />
            <el-option label="专家 (Expert)" value="expert" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="skillDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleAddSkill">添加</el-button>
      </template>
    </el-dialog>

    <!-- 添加项目对话框 -->
    <el-dialog v-model="projectDialogVisible" title="添加项目" width="520px" destroy-on-close>
      <el-form :model="projectForm" :rules="projectRules" ref="projectFormRef" label-position="top">
        <el-form-item label="项目名称" prop="name">
          <el-input v-model="projectForm.name" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="担任角色" prop="role">
          <el-input v-model="projectForm.role" placeholder="如：后端工程师、项目负责人" />
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="projectForm.startDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="选择开始日期"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="projectForm.endDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="选择结束日期（留空表示至今）"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="项目描述">
          <el-input
            v-model="projectForm.description"
            type="textarea"
            :rows="3"
            placeholder="简要描述在该项目中的工作内容..."
            maxlength="300"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="projectDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleAddProject">添加</el-button>
      </template>
    </el-dialog>

    <!-- 添加证书对话框 -->
    <el-dialog v-model="certDialogVisible" title="添加证书" width="480px" destroy-on-close>
      <el-form :model="certForm" :rules="certRules" ref="certFormRef" label-position="top">
        <el-form-item label="证书名称" prop="name">
          <el-input v-model="certForm.name" placeholder="如：Oracle Java SE 11" />
        </el-form-item>
        <el-form-item label="颁发机构" prop="issuer">
          <el-input v-model="certForm.issuer" placeholder="如：Oracle、Microsoft" />
        </el-form-item>
        <el-form-item label="获取日期">
          <el-date-picker
            v-model="certForm.issueDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="选择获取日期"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="有效期至">
          <el-date-picker
            v-model="certForm.expireDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="留空表示长期有效"
            style="width:100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="certDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleAddCert">添加</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { profileApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const auth = useAuthStore()

// 页面状态
const loading = ref(false)
const saving = ref(false)
const isEmpty = ref(false)
const profile = ref(null)

// 对话框可见状态
const basicDialogVisible = ref(false)
const skillDialogVisible = ref(false)
const projectDialogVisible = ref(false)
const certDialogVisible = ref(false)

// 表单 ref
const basicFormRef = ref()
const skillFormRef = ref()
const projectFormRef = ref()
const certFormRef = ref()

// 各表单数据
const basicForm = ref({ birthday: '', joinDate: '', nationality: '', gender: '', bio: '' })
const skillForm = ref({ skillName: '', level: '' })
const projectForm = ref({ name: '', role: '', startDate: '', endDate: '', description: '' })
const certForm = ref({ name: '', issuer: '', issueDate: '', expireDate: '' })

// 表单校验规则
const skillRules = {
  skillName: [{ required: true, message: '请输入技术名称', trigger: 'blur' }],
  level: [{ required: true, message: '请选择熟练程度', trigger: 'change' }]
}
const projectRules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  role: [{ required: true, message: '请输入担任角色', trigger: 'blur' }]
}
const certRules = {
  name: [{ required: true, message: '请输入证书名称', trigger: 'blur' }],
  issuer: [{ required: true, message: '请输入颁发机构', trigger: 'blur' }]
}

// 头像首字母：优先用 profile 数据，回退到 auth store
const avatarInitial = computed(() => {
  const name = profile.value?.name || auth.user?.name || ''
  return name.charAt(0) || '员'
})

// 计算年龄文字
const ageText = computed(() => {
  if (!profile.value?.birthday) return '—'
  const age = dayjs('2026-05-12').diff(dayjs(profile.value.birthday), 'year')
  return `${age} 岁`
})

// 性别映射
const GENDER_MAP = { male: '男性', female: '女性', other: '其他' }
const genderText = computed(() => GENDER_MAP[profile.value?.gender] || '—')

// skill level 对应 el-tag type
function skillTagType(level) {
  const map = { beginner: 'info', intermediate: '', advanced: 'success', expert: 'warning' }
  return map[level] || 'info'
}

// skill level 中文标签
const LEVEL_MAP = { beginner: '入门', intermediate: '中级', advanced: '高级', expert: '专家' }
function levelLabel(level) {
  return LEVEL_MAP[level] || level
}

// 加载个人资料
async function loadProfile() {
  loading.value = true
  isEmpty.value = false
  try {
    profile.value = await profileApi.getProfile()
  } catch (err) {
    if (err?.code === 404 || err?.status === 404) {
      isEmpty.value = true
      profile.value = null
    } else {
      ElMessage.error(err?.message || '加载失败，请刷新重试')
    }
  } finally {
    loading.value = false
  }
}

// 打开基本信息编辑对话框，回填现有数据
function openBasicEdit() {
  basicForm.value = {
    birthday: profile.value?.birthday || '',
    joinDate: profile.value?.joinDate || '',
    nationality: profile.value?.nationality || '',
    gender: profile.value?.gender || '',
    bio: profile.value?.bio || ''
  }
  basicDialogVisible.value = true
}

// 保存基本信息
async function handleSaveBasic() {
  saving.value = true
  try {
    await profileApi.updateBasic(basicForm.value)
    ElMessage.success('保存成功')
    basicDialogVisible.value = false
    await loadProfile()
  } catch (err) {
    ElMessage.error(err?.message || '保存失败，请重试')
  } finally {
    saving.value = false
  }
}

// 打开添加技术栈对话框
function openSkillAdd() {
  skillForm.value = { skillName: '', level: '' }
  skillDialogVisible.value = true
}

// 提交添加技术栈
async function handleAddSkill() {
  await skillFormRef.value.validate(async valid => {
    if (!valid) return
    saving.value = true
    try {
      await profileApi.addSkill(skillForm.value)
      ElMessage.success('技术已添加')
      skillDialogVisible.value = false
      await loadProfile()
    } catch (err) {
      ElMessage.error(err?.message || '添加失败，请重试')
    } finally {
      saving.value = false
    }
  })
}

// 删除技术栈
async function handleDeleteSkill(id) {
  try {
    await ElMessageBox.confirm('确认删除该技术？', '提示', { type: 'warning' })
    await profileApi.deleteSkill(id)
    ElMessage.success('已删除')
    await loadProfile()
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err?.message || '删除失败')
  }
}

// 打开添加项目对话框
function openProjectAdd() {
  projectForm.value = { name: '', role: '', startDate: '', endDate: '', description: '' }
  projectDialogVisible.value = true
}

// 提交添加项目
async function handleAddProject() {
  await projectFormRef.value.validate(async valid => {
    if (!valid) return
    saving.value = true
    try {
      await profileApi.addProject(projectForm.value)
      ElMessage.success('项目已添加')
      projectDialogVisible.value = false
      await loadProfile()
    } catch (err) {
      ElMessage.error(err?.message || '添加失败，请重试')
    } finally {
      saving.value = false
    }
  })
}

// 删除项目
async function handleDeleteProject(id) {
  try {
    await ElMessageBox.confirm('确认删除该项目记录？', '提示', { type: 'warning' })
    await profileApi.deleteProject(id)
    ElMessage.success('已删除')
    await loadProfile()
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err?.message || '删除失败')
  }
}

// 打开添加证书对话框
function openCertAdd() {
  certForm.value = { name: '', issuer: '', issueDate: '', expireDate: '' }
  certDialogVisible.value = true
}

// 提交添加证书
async function handleAddCert() {
  await certFormRef.value.validate(async valid => {
    if (!valid) return
    saving.value = true
    try {
      await profileApi.addCertification(certForm.value)
      ElMessage.success('证书已添加')
      certDialogVisible.value = false
      await loadProfile()
    } catch (err) {
      ElMessage.error(err?.message || '添加失败，请重试')
    } finally {
      saving.value = false
    }
  })
}

// 删除证书
async function handleDeleteCert(id) {
  try {
    await ElMessageBox.confirm('确认删除该证书？', '提示', { type: 'warning' })
    await profileApi.deleteCertification(id)
    ElMessage.success('已删除')
    await loadProfile()
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err?.message || '删除失败')
  }
}

onMounted(loadProfile)
</script>

<style scoped>
/* Hero 区域 */
.hero-card {
  background: linear-gradient(135deg, #1a56db 0%, #1e429f 100%);
  border-radius: 16px;
  padding: 36px 32px;
  display: flex;
  align-items: center;
  gap: 28px;
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;
}

.hero-card::before {
  content: '';
  position: absolute;
  top: -60px;
  right: -40px;
  width: 280px;
  height: 280px;
  background: rgba(255, 255, 255, 0.06);
  border-radius: 50%;
  pointer-events: none;
}

/* 大头像（首字母渐变圆） */
.hero-avatar {
  width: 96px;
  height: 96px;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(255,255,255,0.3) 0%, rgba(255,255,255,0.1) 100%);
  border: 3px solid rgba(255, 255, 255, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  font-weight: 700;
  color: white;
  flex-shrink: 0;
  backdrop-filter: blur(8px);
}

.hero-info {
  flex: 1;
  min-width: 0;
}

.hero-name {
  font-size: 26px;
  font-weight: 700;
  color: white;
  margin: 0 0 8px;
}

.hero-meta {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 10px;
}

.hero-sep {
  opacity: 0.5;
}

.hero-bio {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.6;
  max-width: 480px;
}

.hero-actions {
  flex-shrink: 0;
}

/* 内容网格：2 列布局 */
.profile-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

/* 占满两列 */
.card-full {
  grid-column: 1 / -1;
}

/* 基本信息 grid */
.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

/* 邮箱独占一行 */
.info-item-wide {
  grid-column: 1 / -1;
}

.info-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: #eff6ff;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #1a56db;
  flex-shrink: 0;
}

.info-label {
  font-size: 11px;
  color: #9ca3af;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  margin-bottom: 3px;
}

.info-value {
  font-size: 14px;
  font-weight: 500;
  color: #1a1a2e;
}

/* 技术栈 */
.skills-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.skill-tag {
  font-size: 13px;
  padding: 6px 12px;
  height: auto;
  border-radius: 20px;
}

.skill-level {
  font-size: 11px;
  opacity: 0.7;
  margin-left: 6px;
}

/* 时间线（项目） */
.timeline {
  display: flex;
  flex-direction: column;
  gap: 0;
  padding-left: 16px;
  border-left: 2px solid #e4e7ed;
}

.timeline-item {
  position: relative;
  padding: 0 0 24px 24px;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: -9px;
  top: 4px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #1a56db;
  border: 3px solid white;
  box-shadow: 0 0 0 2px #1a56db;
}

.timeline-content {
  background: #f8faff;
  border-radius: 10px;
  padding: 16px;
  border: 1px solid #e0eaff;
}

.timeline-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.timeline-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
}

.timeline-role {
  font-size: 12px;
  background: #eff6ff;
  color: #1a56db;
  padding: 2px 10px;
  border-radius: 10px;
  font-weight: 500;
}

.timeline-date {
  font-size: 12px;
  color: #9ca3af;
  margin-bottom: 6px;
}

.timeline-desc {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.6;
}

/* 证书网格 */
.cert-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}

.cert-card {
  border: 1px solid #e4e7ed;
  border-radius: 10px;
  padding: 20px;
  transition: box-shadow 0.15s, transform 0.15s;
  position: relative;
}

.cert-card:hover {
  box-shadow: 0 4px 12px rgba(26, 86, 219, 0.1);
  transform: translateY(-2px);
}

.cert-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.cert-icon {
  flex-shrink: 0;
}

.cert-del {
  opacity: 0;
  transition: opacity 0.15s;
}

.cert-card:hover .cert-del {
  opacity: 1;
}

.cert-name {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 4px;
  line-height: 1.4;
}

.cert-issuer {
  font-size: 12px;
  color: #1a56db;
  margin-bottom: 12px;
}

.cert-dates {
  display: flex;
  flex-direction: column;
  gap: 3px;
  font-size: 11px;
  color: #9ca3af;
}

/* 空状态 */
.section-empty {
  padding: 24px 0;
  text-align: center;
  color: #9ca3af;
  font-size: 14px;
}

.empty-profile-state {
  max-width: 600px;
  margin: 60px auto;
}

/* 响应式：小屏单列 */
@media (max-width: 900px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
  .card-full {
    grid-column: 1;
  }
  .hero-card {
    flex-direction: column;
    text-align: center;
  }
  .hero-meta {
    justify-content: center;
  }
  .hero-actions {
    width: 100%;
    display: flex;
    justify-content: center;
  }
}
</style>
