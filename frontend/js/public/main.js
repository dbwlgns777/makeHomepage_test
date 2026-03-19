import { adminLogin, getSiteConfig } from '../shared/api.js';

const JH_gv_app = document.querySelector('#app');
let JH_gv_secretClicks = [];

function categoryCards(JH_lv_categories) {
 return JH_lv_categories
  .filter((JH_lv_item) => JH_lv_item.visible)
  .map((JH_lv_item) => `
   <article class="card">
    <span class="chip">0${JH_lv_item.sortOrder}</span>
    <h3>${JH_lv_item.label}</h3>
    <p>${JH_lv_item.description}</p>
    <a href="#${JH_lv_item.slug}">섹션 보기</a>
   </article>
  `)
  .join('');
}

function pageSections(JH_lv_site) {
 return JH_lv_site.categories
  .filter((JH_lv_item) => JH_lv_item.visible)
  .map((JH_lv_item) => {
   const JH_lv_page = JH_lv_site.pages[JH_lv_item.slug];
   return `
    <section class="section" id="${JH_lv_item.slug}">
     <div class="shell page-grid">
      <div class="panel">
       <p class="eyebrow">${JH_lv_item.label}</p>
       <h2>${JH_lv_page.title}</h2>
       <p style="font-size:1.08rem;color:#334155;">${JH_lv_page.subtitle}</p>
       <p>${JH_lv_page.body}</p>
       <div class="chip">${JH_lv_page.highlight}</div>
      </div>
      <div class="panel">
       <img src="${JH_lv_page.imageUrl}" alt="${JH_lv_item.label} 예시 이미지" />
       <span class="tag">${JH_lv_item.description}</span>
      </div>
     </div>
    </section>
   `;
  })
  .join('');
}

function render(JH_lv_site) {
 const JH_lv_home = JH_lv_site.pages.home;
 JH_gv_app.innerHTML = `
  <header class="header">
   <div class="shell inner">
    <a href="#top" class="brand">${JH_lv_site.companyName}</a>
    <nav class="nav">
     <a href="#top">메인</a>
     ${JH_lv_site.categories.filter((JH_lv_item) => JH_lv_item.visible).map((JH_lv_item) => `<a href="#${JH_lv_item.slug}">${JH_lv_item.label}</a>`).join('')}
     <a href="./admin.html">관리자 페이지</a>
    </nav>
   </div>
  </header>

  <section class="hero" id="top" style="background-image:linear-gradient(rgba(11,37,69,.58), rgba(11,37,69,.75)), url('${JH_lv_site.heroImageUrl}')">
   <div class="shell content">
    <p class="eyebrow">Precision Manufacturing Partner</p>
    <h1>${JH_lv_site.heroTitle}</h1>
    <p>${JH_lv_site.heroSubtitle}</p>
    <div class="button-row">
     <a class="button" href="#main-overview">회사 강점 보기</a>
     <a class="ghost-button" href="#categories">카테고리 탐색</a>
    </div>
   </div>
  </section>

  <section class="section" id="main-overview">
   <div class="shell grid-two">
    <div class="panel">
     <p class="eyebrow">Main Homepage</p>
     <h2>${JH_lv_home.title}</h2>
     <p style="font-size:1.08rem;color:#334155;">${JH_lv_home.subtitle}</p>
     <p>${JH_lv_home.body}</p>
     <div class="chip">${JH_lv_home.highlight}</div>
    </div>
    <div class="panel">
     <img src="${JH_lv_home.imageUrl}" alt="메인 홈페이지 예시 이미지" />
    </div>
   </div>
  </section>

  <section class="section" id="categories">
   <div class="shell">
    <div class="section-head">
     <p class="eyebrow">Flexible Categories</p>
     <h2>언제든 추가·삭제 가능한 유동적 메뉴 구조</h2>
     <p>회사소개, 제품소개, 고객센터는 기본 제공되며, 이후 사업영역이나 자료실 같은 카테고리도 관리자에서 바로 확장할 수 있습니다.</p>
    </div>
    <div class="card-grid">${categoryCards(JH_lv_site.categories)}</div>
   </div>
  </section>

  ${pageSections(JH_lv_site)}

  <section class="section">
   <div class="shell metric-grid">
    <article class="metric"><strong>Separate UI</strong><span>사용자 홈페이지와 관리자 화면을 HTML/모듈 단위로 분리했습니다.</span></article>
    <article class="metric"><strong>Hidden Login</strong><span>푸터의 회사명을 빠르게 5번 누르면 로그인 창이 열립니다.</span></article>
    <article class="metric"><strong>Flexible Data</strong><span>카테고리와 페이지 내용은 관리자에서 자유롭게 관리됩니다.</span></article>
   </div>
  </section>

  <footer class="footer">
   <div class="shell inner">
    <div>
     <h3>${JH_lv_site.companyName}</h3>
     <p>정밀 제조, 품질 신뢰, 고객 대응을 소개하는 기업 홈페이지 예시입니다.</p>
    </div>
    <button type="button" class="secret" id="secret-trigger">© 2026 ${JH_lv_site.companyName}</button>
   </div>
  </footer>

  <div class="modal" id="login-modal">
   <div class="modal-panel">
    <div class="modal-head">
     <h2>숨겨진 관리자 로그인</h2>
     <button type="button" class="ghost-button" id="close-modal">닫기</button>
    </div>
    <p>푸터의 회사명을 빠르게 5번 클릭하면 로그인 모달이 열립니다.</p>
    <form id="login-form" class="stack">
     <label>ID<input name="username" value="admin" /></label>
     <label>Password<input name="password" type="password" value="test1234!" /></label>
     <button class="button" type="submit">관리자 로그인</button>
     <div id="login-error"></div>
    </form>
   </div>
  </div>
 `;

 const JH_lv_modal = document.querySelector('#login-modal');
 const JH_lv_errorBox = document.querySelector('#login-error');

 document.querySelector('#secret-trigger').addEventListener('click', () => {
  const JH_lv_now = Date.now();
  JH_gv_secretClicks = [...JH_gv_secretClicks, JH_lv_now].filter((JH_lv_time) => JH_lv_now - JH_lv_time < 2400);
  if (JH_gv_secretClicks.length >= 5) {
   JH_lv_modal.classList.add('open');
   JH_gv_secretClicks = [];
  }
 });

 document.querySelector('#close-modal').addEventListener('click', () => JH_lv_modal.classList.remove('open'));
 JH_lv_modal.addEventListener('click', (JH_lv_event) => {
  if (JH_lv_event.target === JH_lv_modal) {
   JH_lv_modal.classList.remove('open');
  }
 });

 document.querySelector('#login-form').addEventListener('submit', async (JH_lv_event) => {
  JH_lv_event.preventDefault();
  const JH_lv_formData = new FormData(JH_lv_event.currentTarget);
  try {
   const JH_lv_result = await adminLogin(JH_lv_formData.get('username'), JH_lv_formData.get('password'));
   localStorage.setItem('admin-token', JH_lv_result.token);
   localStorage.setItem('admin-username', JH_lv_result.username);
   window.location.href = './admin.html';
  } catch (JH_lv_error) {
   JH_lv_errorBox.className = 'error';
   JH_lv_errorBox.textContent = JH_lv_error.message;
  }
 });
}

getSiteConfig()
 .then(render)
 .catch((JH_lv_error) => {
  JH_gv_app.innerHTML = `<div class="shell section"><div class="error">백엔드 연결에 실패했습니다: ${JH_lv_error.message}</div></div>`;
 });
