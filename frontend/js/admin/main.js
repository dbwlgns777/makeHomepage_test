import { createCategory, getAdminConfig, removeCategory, updateCategory, updatePage } from '../shared/api.js';

const JH_gv_app = document.querySelector('#admin-app');
const JH_gv_token = localStorage.getItem('admin-token');

function renderUnauthorized() {
 JH_gv_app.innerHTML = `
  <div class="shell section">
   <div class="error">관리자 인증이 필요합니다. 사용자 홈페이지 하단의 회사명을 빠르게 5번 클릭해 숨겨진 로그인 창을 열어주세요.</div>
   <div class="button-row"><a class="button" href="./index.html">사용자 홈페이지로 이동</a></div>
  </div>
 `;
}

function categoryEditor(JH_lv_category) {
 return `
  <div class="category-item" data-id="${JH_lv_category.id}">
   <div class="form-grid">
    <label>Slug<input name="slug" value="${JH_lv_category.slug}" /></label>
    <label>이름<input name="label" value="${JH_lv_category.label}" /></label>
    <label class="full">설명<input name="description" value="${JH_lv_category.description}" /></label>
    <label>순서<input name="sortOrder" type="number" value="${JH_lv_category.sortOrder}" /></label>
    <label class="inline-toggle"><input name="visible" type="checkbox" ${JH_lv_category.visible ? 'checked' : ''} />노출</label>
   </div>
   <div class="actions">
    <button class="button save-category">저장</button>
    <button class="ghost-button delete-category" style="color:#0f172a;border-color:#cbd5e1;background:#fff;">삭제</button>
   </div>
  </div>
 `;
}

function pageOptions(JH_lv_site) {
 return Object.keys(JH_lv_site.pages).map((JH_lv_key) => `<option value="${JH_lv_key}">${JH_lv_key}</option>`).join('');
}

function pageForm(JH_lv_page) {
 return `
  <div class="form-grid">
   <label>제목<input name="title" value="${JH_lv_page.title}" /></label>
   <label>서브타이틀<input name="subtitle" value="${JH_lv_page.subtitle}" /></label>
   <label class="full">강조문구<input name="highlight" value="${JH_lv_page.highlight}" /></label>
   <label class="full">이미지 URL<input name="imageUrl" value="${JH_lv_page.imageUrl}" /></label>
   <label class="full">본문<textarea name="body">${JH_lv_page.body}</textarea></label>
  </div>
 `;
}

async function load() {
 if (!JH_gv_token) {
  renderUnauthorized();
  return;
 }

 try {
  const JH_lv_site = await getAdminConfig(JH_gv_token);
  let JH_lv_selectedPageKey = Object.keys(JH_lv_site.pages).includes('company') ? 'company' : Object.keys(JH_lv_site.pages)[0];

  const JH_lv_render = (JH_lv_message = '', JH_lv_errorMessage = '') => {
   const JH_lv_page = JH_lv_site.pages[JH_lv_selectedPageKey];
   JH_gv_app.innerHTML = `
    <div class="admin-layout">
     <aside class="sidebar">
      <h2>${JH_lv_site.companyName} 관리자</h2>
      <p>사용자 화면과 분리된 전용 관리자 페이지입니다.</p>
      <nav>
       <a href="./index.html">사용자 홈페이지</a>
       <button type="button" id="logout">로그아웃</button>
      </nav>
     </aside>
     <main class="admin-main stack">
      <section class="editor-card">
       <p class="eyebrow">Admin Dashboard</p>
       <h1>회사소개 · 제품소개 · 고객센터 관리</h1>
       <p>카테고리를 자유롭게 추가/삭제하고, 각 페이지의 제목/본문/이미지를 수정할 수 있습니다.</p>
       ${JH_lv_message ? `<div class="notice">${JH_lv_message}</div>` : ''}
       ${JH_lv_errorMessage ? `<div class="error">${JH_lv_errorMessage}</div>` : ''}
      </section>

      <section class="admin-grid">
       <form class="editor-card stack" id="create-category-form">
        <h2>카테고리 추가</h2>
        <div class="form-grid">
         <label>Slug<input name="slug" placeholder="example" /></label>
         <label>이름<input name="label" placeholder="사업영역" /></label>
         <label class="full">설명<input name="description" placeholder="새 메뉴 설명" /></label>
         <label>순서<input name="sortOrder" type="number" value="4" /></label>
         <label class="inline-toggle"><input name="visible" type="checkbox" checked />노출</label>
        </div>
        <button class="button" type="submit">카테고리 생성</button>
       </form>

       <section class="editor-card stack">
        <h2>카테고리 목록</h2>
        ${JH_lv_site.categories.map(categoryEditor).join('')}
       </section>
      </section>

      <section class="editor-card stack">
       <div class="row-head">
        <div>
         <h2>페이지 내용 편집</h2>
         <p>선택한 페이지의 문구와 이미지를 수정합니다.</p>
        </div>
        <select id="page-selector">${pageOptions(JH_lv_site)}</select>
       </div>
       <form id="page-form" class="stack">
        ${pageForm(JH_lv_page)}
        <button class="button" type="submit">페이지 저장</button>
       </form>
      </section>
     </main>
    </div>
   `;

   document.querySelector('#page-selector').value = JH_lv_selectedPageKey;
   document.querySelector('#logout').addEventListener('click', () => {
    localStorage.removeItem('admin-token');
    localStorage.removeItem('admin-username');
    window.location.href = './index.html';
   });

   document.querySelector('#create-category-form').addEventListener('submit', async (JH_lv_event) => {
    JH_lv_event.preventDefault();
    const JH_lv_formData = new FormData(JH_lv_event.currentTarget);
    try {
     const JH_lv_created = await createCategory(JH_gv_token, {
      slug: JH_lv_formData.get('slug'),
      label: JH_lv_formData.get('label'),
      description: JH_lv_formData.get('description'),
      sortOrder: Number(JH_lv_formData.get('sortOrder')),
      visible: JH_lv_formData.get('visible') === 'on',
     });
     JH_lv_site.categories.push(JH_lv_created);
     JH_lv_site.pages[JH_lv_created.slug] = {
      pageKey: JH_lv_created.slug,
      title: JH_lv_created.label,
      subtitle: JH_lv_created.description,
      body: '새 카테고리 본문을 입력해 주세요.',
      imageUrl: 'https://images.unsplash.com/photo-1520607162513-77705c0f0d4a?auto=format&fit=crop&w=1200&q=80',
      highlight: '새로운 카테고리',
     };
     JH_lv_selectedPageKey = JH_lv_created.slug;
     JH_lv_render('카테고리를 추가했습니다.');
    } catch (JH_lv_error) {
     JH_lv_render('', JH_lv_error.message);
    }
   });

   document.querySelectorAll('.category-item').forEach((JH_lv_item) => {
    const JH_lv_id = Number(JH_lv_item.dataset.id);
    JH_lv_item.querySelector('.save-category').addEventListener('click', async () => {
     try {
      const JH_lv_payload = {
       slug: JH_lv_item.querySelector('[name="slug"]').value.trim(),
       label: JH_lv_item.querySelector('[name="label"]').value.trim(),
       description: JH_lv_item.querySelector('[name="description"]').value.trim(),
       sortOrder: Number(JH_lv_item.querySelector('[name="sortOrder"]').value),
       visible: JH_lv_item.querySelector('[name="visible"]').checked,
      };
      const JH_lv_updated = await updateCategory(JH_gv_token, JH_lv_id, JH_lv_payload);
      const JH_lv_old = JH_lv_site.categories.find((JH_lv_category) => JH_lv_category.id === JH_lv_id);
      if (JH_lv_old && JH_lv_old.slug !== JH_lv_updated.slug) {
       JH_lv_site.pages[JH_lv_updated.slug] = { ...JH_lv_site.pages[JH_lv_old.slug], pageKey: JH_lv_updated.slug };
       delete JH_lv_site.pages[JH_lv_old.slug];
      }
      Object.assign(JH_lv_site.categories.find((JH_lv_category) => JH_lv_category.id === JH_lv_id), JH_lv_updated);
      JH_lv_render('카테고리를 저장했습니다.');
     } catch (JH_lv_error) {
      JH_lv_render('', JH_lv_error.message);
     }
    });

    JH_lv_item.querySelector('.delete-category').addEventListener('click', async () => {
     try {
      await removeCategory(JH_gv_token, JH_lv_id);
      const JH_lv_target = JH_lv_site.categories.find((JH_lv_category) => JH_lv_category.id === JH_lv_id);
      if (JH_lv_target) {
       delete JH_lv_site.pages[JH_lv_target.slug];
      }
      JH_lv_site.categories = JH_lv_site.categories.filter((JH_lv_category) => JH_lv_category.id !== JH_lv_id);
      if (!JH_lv_site.pages[JH_lv_selectedPageKey]) {
       JH_lv_selectedPageKey = Object.keys(JH_lv_site.pages)[0];
      }
      JH_lv_render('카테고리를 삭제했습니다.');
     } catch (JH_lv_error) {
      JH_lv_render('', JH_lv_error.message);
     }
    });
   });

   document.querySelector('#page-selector').addEventListener('change', (JH_lv_event) => {
    JH_lv_selectedPageKey = JH_lv_event.target.value;
    JH_lv_render(JH_lv_message, JH_lv_errorMessage);
   });

   document.querySelector('#page-form').addEventListener('submit', async (JH_lv_event) => {
    JH_lv_event.preventDefault();
    const JH_lv_formData = new FormData(JH_lv_event.currentTarget);
    try {
     JH_lv_site.pages[JH_lv_selectedPageKey] = await updatePage(JH_gv_token, JH_lv_selectedPageKey, {
      title: JH_lv_formData.get('title'),
      subtitle: JH_lv_formData.get('subtitle'),
      highlight: JH_lv_formData.get('highlight'),
      imageUrl: JH_lv_formData.get('imageUrl'),
      body: JH_lv_formData.get('body'),
     });
     JH_lv_render('페이지 내용을 저장했습니다.');
    } catch (JH_lv_error) {
     JH_lv_render('', JH_lv_error.message);
    }
   });
  };

  JH_lv_render();
 } catch (JH_lv_error) {
  JH_gv_app.innerHTML = `<div class="shell section"><div class="error">관리자 데이터를 불러오지 못했습니다: ${JH_lv_error.message}</div></div>`;
 }
}

load();
