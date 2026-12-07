<template>
  <div class="qh-page publish-page">
    <div class="qh-container">
      <div class="publish-head">
        <div>
          <h1>{{ isEdit ? '编辑这件闲置' : '发布一件闲置' }}</h1>
          <p>填写商品成色、价格和校内交付地点。发布前可以在右侧预览。</p>
        </div>
        <div class="head-steps">
          <span class="active">01 填写信息</span>
          <i></i>
          <span>02 等待确认</span>
          <i></i>
          <span>03 当面交易</span>
        </div>
      </div>

      <div class="publish-layout">
        <div class="form-panel qh-panel">
          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="publish-form">
            <section class="form-section">
              <div class="section-label"><span>01</span> 基本信息</div>
              <el-form-item label="商品标题" prop="title">
                <el-input v-model="form.title" maxlength="60" show-word-limit placeholder="一句话说清楚是什么，例如：Java 核心技术卷 I 第 12 版" />
              </el-form-item>
              <div class="two-col">
                <el-form-item label="商品分类" prop="categoryId">
                  <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                    <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
                  </el-select>
                </el-form-item>
                <el-form-item label="交易地点" prop="tradeLocation">
                  <el-input v-model="form.tradeLocation" maxlength="60" placeholder="例如：图书馆东门" />
                </el-form-item>
              </div>
              <el-form-item label="商品成色" prop="conditionLevel">
                <div class="condition-grid">
                  <button
                    v-for="item in conditions"
                    :key="item.value"
                    type="button"
                    class="condition-card"
                    :class="{ active: form.conditionLevel === item.value }"
                    @click="form.conditionLevel = item.value"
                  >
                    <strong>{{ item.value }}</strong>
                    <span>{{ item.desc }}</span>
                  </button>
                </div>
              </el-form-item>
            </section>

            <section class="form-section">
              <div class="section-label"><span>02</span> 价格与描述</div>
              <div class="two-col">
                <el-form-item label="售价（元）" prop="price">
                  <el-input-number v-model="form.price" :min="0.01" :max="999999" :precision="2" :controls="false" style="width: 100%" placeholder="0.00" />
                </el-form-item>
                <el-form-item label="购入原价（选填）">
                  <el-input-number v-model="form.originalPrice" :min="0" :max="999999" :precision="2" :controls="false" style="width: 100%" placeholder="帮助买家判断性价比" />
                </el-form-item>
              </div>
              <el-form-item label="详细描述" prop="description">
                <el-input
                  v-model="form.description"
                  type="textarea"
                  :rows="6"
                  maxlength="1000"
                  show-word-limit
                  placeholder="写清购买时间、使用情况、有无瑕疵、配件是否齐全，以及你希望的交易时间。"
                />
              </el-form-item>
            </section>

            <section class="form-section">
              <div class="section-label"><span>03</span> 商品图片</div>
              <el-form-item prop="images">
                <el-upload
                  v-model:file-list="fileList"
                  class="image-uploader"
                  action="/api/upload/image"
                  :headers="uploadHeaders"
                  list-type="picture-card"
                  :limit="6"
                  :before-upload="beforeUpload"
                  :on-success="onUploadSuccess"
                  :on-error="onUploadError"
                  :on-remove="onRemove"
                  :on-exceed="onExceed"
                  accept="image/jpeg,image/png,image/webp"
                >
                  <div class="upload-entry">
                    <el-icon><Plus /></el-icon>
                    <span>添加图片</span>
                  </div>
                </el-upload>
                <div class="upload-tip">最多 6 张，支持 JPG、PNG、WebP，单张不超过 5MB。第一张会作为封面。</div>
              </el-form-item>
            </section>

            <div class="form-actions">
              <el-button @click="router.back()">取消</el-button>
              <el-button type="primary" size="large" :loading="saving" @click="submit">
                {{ isEdit ? '保存修改' : '发布闲置' }}
              </el-button>
            </div>
          </el-form>
        </div>

        <aside class="side">
          <div class="preview-card qh-panel">
            <div class="preview-label">发布预览</div>
            <div class="preview-cover">
              <img :src="listingImage(images[0]) || fallback" alt="预览图" />
            </div>
            <div class="preview-body">
              <h3>{{ form.title || '你的商品标题会显示在这里' }}</h3>
              <div class="preview-price"><span>¥</span>{{ form.price ? Number(form.price).toFixed(2) : '0.00' }}</div>
              <p>{{ form.conditionLevel || '成色' }} · {{ form.tradeLocation || '交易地点' }}</p>
            </div>
          </div>

          <div class="rule-card">
            <h4>发布前请确认</h4>
            <p><span>01</span> 图片为实物拍摄，不使用网图或明显失真的照片。</p>
            <p><span>02</span> 如实说明划痕、缺件、维修等情况，避免后续纠纷。</p>
            <p><span>03</span> 不发布违禁品、危险品、虚拟账号及校规禁止交易的物品。</p>
          </div>

          <div class="quote-card">
            <span>“</span>
            <p>一件物品的价值，不该停在毕业打包的纸箱里。</p>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { listingImage } from '../utils/listingImage'
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { categoryApi, productApi } from '../api'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const { state } = useUserStore()
const formRef = ref(null)
const categories = ref([])
const images = ref([])
const fileList = ref([])
const saving = ref(false)
const fallback = 'data:image/svg+xml;charset=UTF-8,%3Csvg%20width%3D%22600%22%20height%3D%22450%22%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%3E%3Crect%20width%3D%22600%22%20height%3D%22450%22%20fill%3D%22%23eee9dd%22%2F%3E%3Ctext%20x%3D%22300%22%20y%3D%22230%22%20text-anchor%3D%22middle%22%20fill%3D%22%23918b7d%22%20font-size%3D%2224%22%20font-family%3D%22Microsoft%20YaHei%22%3E%E4%B8%8A%E4%BC%A0%E5%95%86%E5%93%81%E5%9B%BE%3C%2Ftext%3E%3C%2Fsvg%3E'
const isEdit = computed(() => Boolean(route.params.id))
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${state.token}` }))
const conditions = [
  { value: '全新', desc: '未拆封或未使用' },
  { value: '几乎全新', desc: '仅拆封或使用一两次' },
  { value: '轻微使用痕迹', desc: '正常使用，无明显瑕疵' },
  { value: '明显使用痕迹', desc: '有可见磨损，功能正常' }
]

const form = reactive({
  title: '',
  categoryId: '',
  tradeLocation: '',
  conditionLevel: '',
  price: null,
  originalPrice: null,
  description: '',
  images: []
})

const rules = {
  title: [
    { required: true, message: '请填写商品标题', trigger: 'blur' },
    { min: 2, max: 60, message: '标题长度为 2-60 个字符', trigger: 'blur' }
  ],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  tradeLocation: [{ required: true, message: '请填写交易地点', trigger: 'blur' }],
  conditionLevel: [{ required: true, message: '请选择商品成色', trigger: 'change' }],
  price: [{ required: true, message: '请填写售价', trigger: 'blur' }],
  description: [
    { required: true, message: '请填写商品描述', trigger: 'blur' },
    { min: 5, max: 1000, message: '描述长度为 5-1000 个字符', trigger: 'blur' }
  ],
  images: [{ type: 'array', required: true, min: 1, message: '请至少上传一张商品图片', trigger: 'change' }]
}

function beforeUpload(file) {
  const okType = ['image/jpeg', 'image/png', 'image/webp'].includes(file.type)
  if (!okType) {
    ElMessage.error('仅支持 JPG、PNG、WebP 格式的图片')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('单张图片不能超过 5MB')
    return false
  }
  return true
}

function onUploadSuccess(response, uploadFile) {
  if (response.code !== 0) {
    ElMessage.error(response.message || '图片上传失败')
    fileList.value = fileList.value.filter((item) => item.uid !== uploadFile.uid)
    return
  }
  const url = response.data.url
  uploadFile.url = url
  if (!images.value.includes(url)) images.value.push(url)
  form.images = [...images.value]
  formRef.value?.validateField('images').catch(() => {})
}

function onUploadError() {
  ElMessage.error('图片上传失败，请检查网络后重试')
}

function onRemove(uploadFile) {
  const url = uploadFile.url || uploadFile.response?.data?.url
  images.value = images.value.filter((item) => item !== url)
  form.images = [...images.value]
}

function onExceed() {
  ElMessage.warning('最多上传 6 张图片')
}

async function loadCategories() {
  try {
    categories.value = await categoryApi.list()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function loadProduct() {
  if (!isEdit.value) return
  try {
    const data = await productApi.detail(route.params.id)
    if (data.sellerId !== state.user?.id) {
      ElMessage.error('只能编辑自己发布的商品')
      router.replace('/user')
      return
    }
    Object.assign(form, {
      title: data.title,
      categoryId: data.categoryId,
      tradeLocation: data.tradeLocation,
      conditionLevel: data.conditionLevel,
      price: Number(data.price),
      originalPrice: data.originalPrice ? Number(data.originalPrice) : null,
      description: data.description
    })
    images.value = data.images || []
    form.images = [...images.value]
    fileList.value = images.value.map((url, index) => ({ name: `商品图 ${index + 1}`, url, uid: `old-${index}` }))
  } catch (e) {
    ElMessage.error(e.message)
    router.replace('/user')
  }
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    ElMessage.warning('还有必填信息没有完成')
    return
  }
  if (!images.value.length) {
    ElMessage.warning('请至少上传一张商品图片')
    return
  }
  saving.value = true
  const payload = {
    title: form.title.trim(),
    categoryId: form.categoryId,
    tradeLocation: form.tradeLocation.trim(),
    conditionLevel: form.conditionLevel,
    price: form.price,
    originalPrice: form.originalPrice || null,
    description: form.description.trim(),
    images: images.value
  }
  try {
    const result = isEdit.value
      ? await productApi.update(route.params.id, payload)
      : await productApi.create(payload)
    ElMessage.success(isEdit.value ? '修改已保存' : '发布成功，等待下一位同学发现它')
    router.push(`/product/${result.id}`)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await loadCategories()
  await loadProduct()
})
</script>

<style scoped>
.publish-page {
  background: #f8f4ec;
}

.publish-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 20px;
  padding: 6px 0 26px;
}

.page-eyebrow {
  color: #a18566;
  font-family: Georgia, serif;
  font-size: 9px;
  letter-spacing: 2px;
}

.publish-head h1 {
  margin: 10px 0 9px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 32px;
  font-weight: 700;
}

.publish-head p {
  margin: 0;
  color: #7b857e;
  font-size: 12px;
}

.head-steps {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #a2aaa4;
  font-size: 10px;
}

.head-steps .active {
  color: var(--qh-green);
}

.head-steps i {
  width: 22px;
  height: 1px;
  background: #d8d0c3;
}

.publish-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 26px;
  align-items: start;
}

.form-panel {
  padding: 30px 34px;
}

.form-section {
  padding: 4px 0 15px;
  border-bottom: 1px solid #f0ebe1;
  margin-bottom: 20px;
}

.section-label {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-bottom: 18px;
  color: #3d4d43;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 17px;
  font-weight: 600;
}

.section-label span {
  color: #b99772;
  font-family: Georgia, serif;
  font-size: 11px;
  font-weight: 400;
}

.two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.publish-form :deep(.el-form-item__label) {
  padding-bottom: 6px !important;
  color: #647169;
  font-size: 12px;
}

.publish-form :deep(.el-input__wrapper),
.publish-form :deep(.el-textarea__inner),
.publish-form :deep(.el-select__wrapper) {
  background: #fcfaf5;
}

.condition-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  width: 100%;
}

.condition-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  padding: 11px 10px;
  border: 1px solid #e7dfd2;
  border-radius: 8px;
  background: #fcfaf5;
  text-align: left;
  cursor: pointer;
  transition: 0.2s;
}

.condition-card strong {
  font-size: 11px;
  font-weight: 500;
}

.condition-card span {
  color: #9aa39d;
  font-size: 9px;
  line-height: 1.4;
}

.condition-card:hover {
  border-color: #b7ccbf;
}

.condition-card.active {
  border-color: var(--qh-green);
  background: #edf4ef;
}

.condition-card.active strong {
  color: var(--qh-green-dark);
}

.image-uploader :deep(.el-upload--picture-card),
.image-uploader :deep(.el-upload-list__item) {
  width: 104px;
  height: 104px;
  border-radius: 8px;
}

.image-uploader :deep(.el-upload--picture-card) {
  background: #fbf8f1;
  border-color: #ddd4c5;
}

.upload-entry {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  color: #9a9184;
  font-size: 10px;
}

.upload-entry .el-icon {
  font-size: 21px;
}

.upload-tip {
  margin-top: 8px;
  color: #9ba39d;
  font-size: 10px;
  line-height: 1.6;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 6px;
}

.form-actions .el-button--primary {
  min-width: 140px;
}

.side {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 94px;
}

.preview-card {
  overflow: hidden;
}

.preview-label {
  padding: 12px 14px;
  border-bottom: 1px solid #eee8dc;
  color: #8f7f6c;
  font-size: 10px;
  letter-spacing: 1px;
}

.preview-cover {
  aspect-ratio: 4 / 3;
  background: #ece7db;
}

.preview-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-body {
  padding: 13px;
}

.preview-body h3 {
  margin: 0;
  height: 38px;
  overflow: hidden;
  font-size: 13px;
  font-weight: 500;
  line-height: 1.5;
}

.preview-price {
  margin-top: 8px;
  color: #b45f2f;
  font-family: Georgia, "Times New Roman", serif;
  font-size: 23px;
  font-weight: 700;
}

.preview-price span {
  margin-right: 2px;
  font-size: 12px;
}

.preview-body p {
  margin: 6px 0 0;
  color: #98a09a;
  font-size: 10px;
}

.rule-card {
  padding: 18px;
  border-radius: 12px;
  background: #fffdf9;
  border: 1px solid var(--qh-line);
}

.rule-card h4 {
  margin: 0 0 12px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 14px;
}

.rule-card p {
  display: flex;
  gap: 7px;
  margin: 0 0 9px;
  color: #778279;
  font-size: 10px;
  line-height: 1.7;
}

.rule-card p span {
  color: #c09163;
  font-family: Georgia, serif;
  font-size: 9px;
}

.quote-card {
  padding: 18px;
  border-radius: 12px;
  background: #243b30;
  color: #dfe8e1;
}

.quote-card span {
  color: #d9a877;
  font-family: Georgia, serif;
  font-size: 35px;
  line-height: 0.8;
}

.quote-card p {
  margin: 4px 0 0;
  color: #b7c5bb;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 12px;
  line-height: 1.9;
}

@media (max-width: 1000px) {
  .publish-layout {
    grid-template-columns: 1fr;
  }

  .side {
    position: static;
    display: grid;
    grid-template-columns: 1fr 1fr;
  }

  .preview-card {
    grid-row: span 2;
  }
}

@media (max-width: 760px) {
  .publish-head {
    display: block;
  }

  .head-steps {
    margin-top: 14px;
  }

  .form-panel {
    padding: 20px 16px;
  }

  .two-col {
    grid-template-columns: 1fr;
    gap: 0;
  }

  .condition-grid {
    grid-template-columns: 1fr 1fr;
  }

  .side {
    display: flex;
  }
}
</style>
