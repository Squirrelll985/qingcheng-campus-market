<template>
  <footer class="footer">
    <div class="qh-container footer-grid">
      <div class="footer-brand">
        <strong>青橙二手</strong>
        <p>让闲置物品在校园里继续被需要。<br />当面交易，描述真实，彼此守信。</p>
      </div>
      <div>
        <h4>逛一逛</h4>
        <router-link to="/search">全部闲置</router-link>
        <router-link to="/search?sort=hot">热门好物</router-link>
        <router-link to="/publish">发布闲置</router-link>
      </div>
      <div>
        <h4>交易须知</h4>
        <span>建议校内公共场所面交</span>
        <span>确认商品后再完成交易</span>
        <span>遇到违规商品可联系管理员</span>
      </div>
      <div>
        <h4>关于平台</h4>
        <span>青橙科技 · 校园生活服务</span>
        <span>课程设计作品 · 2026</span>
        <span>技术支持：Spring Boot + Vue3</span>
      </div>
    </div>
    <div class="footer-bottom">
      <div class="qh-container">© 2026 青橙校园二手物品交易平台 · 仅用于教学演示</div>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  margin-top: 30px;
  background: #243b30;
  color: #d8e2db;
}

.footer-grid {
  display: grid;
  grid-template-columns: 1.6fr 1fr 1.2fr 1.2fr;
  gap: 36px;
  padding-top: 46px;
  padding-bottom: 38px;
}

.footer-brand strong {
  font-family: "Noto Serif SC", "Songti SC", "SimSun", serif;
  font-size: 24px;
  color: #f7f3ea;
  letter-spacing: 1px;
}

.footer-brand p {
  margin: 12px 0 0;
  color: #a8b9af;
  font-size: 12px;
  line-height: 1.9;
}

.footer h4 {
  margin: 0 0 14px;
  color: #f7f3ea;
  font-size: 13px;
  font-weight: 500;
}

.footer a,
.footer span {
  display: block;
  margin-bottom: 9px;
  color: #a8b9af;
  font-size: 12px;
  line-height: 1.6;
}

.footer a:hover {
  color: #f0c79f;
}

.footer-bottom {
  border-top: 1px solid rgba(255, 255, 255, 0.09);
  padding: 16px 0;
  color: #7f9287;
  font-size: 11px;
}

@media (max-width: 760px) {
  .footer-grid {
    grid-template-columns: 1fr 1fr;
    gap: 24px;
    padding-top: 32px;
  }

  .footer-brand {
    grid-column: span 2;
  }
}
</style>
