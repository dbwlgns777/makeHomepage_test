import { adminLogin, getSiteConfig } from '../shared/api.js';

const app = document.querySelector('#app');
let secretClicks = [];

function categoryCards(categories) {
  return categories
    .filter((item) => item.visible)
    .map((item) => `
      <article class="card">
        <span class="chip">0${item.sortOrder}</span>
        <h3>${item.label}</h3>
        <p>${item.description}</p>
        <a href="#${item.slug}">섹션 보기</a>
      </article>
    `)
    .join('');
}

function pageSections(site) {
  return site.categories
    .filter((item) => item.visible)
    .map((item) => {
      const page = site.pages[item.slug];
      return `
        <section class="section" id="${item.slug}">
          <div class="shell page-grid">
            <div class="panel">
              <p class="eyebrow">${item.label}</p>
              <h2>${page.title}</h2>
              <p style="font-size:1.08rem;color:#334155;">${page.subtitle}</p>
              <p>${page.body}</p>
              <div class="chip">${page.highlight}</div>
            </div>
            <div class="panel">
              <img src="${page.imageUrl}" alt="${item.label} 예시 이미지" />
              <span class="tag">${item.description}</span>
            </div>
          </div>
        </section>
      `;
    })
    .join('');
}

function render(site) {
  const home = site.pages.home;
  app.innerHTML = `
    <header class="header">
      <div class="shell inner">
        <a href="#top" class="brand">${site.companyName}</a>
        <nav class="nav">
          <a href="#top">메인</a>
          ${site.categories.filter((item) => item.visible).map((item) => `<a href="#${item.slug}">${item.label}</a>`).join('')}
          <a href="./admin.html">관리자 페이지</a>
        </nav>
      </div>
    </header>

    <section class="hero" id="top" style="background-image:linear-gradient(rgba(11,37,69,.58), rgba(11,37,69,.75)), url('${site.heroImageUrl}')">
      <div class="shell content">
        <p class="eyebrow">Precision Manufacturing Partner</p>
        <h1>${site.heroTitle}</h1>
        <p>${site.heroSubtitle}</p>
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
          <h2>${home.title}</h2>
          <p style="font-size:1.08rem;color:#334155;">${home.subtitle}</p>
          <p>${home.body}</p>
          <div class="chip">${home.highlight}</div>
        </div>
        <div class="panel">
          <img src="${home.imageUrl}" alt="메인 홈페이지 예시 이미지" />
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
        <div class="card-grid">${categoryCards(site.categories)}</div>
      </div>
    </section>

    ${pageSections(site)}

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
          <h3>${site.companyName}</h3>
          <p>정밀 제조, 품질 신뢰, 고객 대응을 소개하는 기업 홈페이지 예시입니다.</p>
        </div>
        <button type="button" class="secret" id="secret-trigger">© 2026 ${site.companyName}</button>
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

  const modal = document.querySelector('#login-modal');
  const errorBox = document.querySelector('#login-error');

  document.querySelector('#secret-trigger').addEventListener('click', () => {
    const now = Date.now();
    secretClicks = [...secretClicks, now].filter((time) => now - time < 2400);
    if (secretClicks.length >= 5) {
      modal.classList.add('open');
      secretClicks = [];
    }
  });

  document.querySelector('#close-modal').addEventListener('click', () => modal.classList.remove('open'));
  modal.addEventListener('click', (event) => {
    if (event.target === modal) {
      modal.classList.remove('open');
    }
  });

  document.querySelector('#login-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    const formData = new FormData(event.currentTarget);
    try {
      const result = await adminLogin(formData.get('username'), formData.get('password'));
      localStorage.setItem('admin-token', result.token);
      localStorage.setItem('admin-username', result.username);
      window.location.href = './admin.html';
    } catch (error) {
      errorBox.className = 'error';
      errorBox.textContent = error.message;
    }
  });
}

getSiteConfig()
  .then(render)
  .catch((error) => {
    app.innerHTML = `<div class="shell section"><div class="error">백엔드 연결에 실패했습니다: ${error.message}</div></div>`;
  });
