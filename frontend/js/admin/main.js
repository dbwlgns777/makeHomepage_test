import { createCategory, getAdminConfig, removeCategory, updateCategory, updatePage } from '../shared/api.js';

const app = document.querySelector('#admin-app');
const token = localStorage.getItem('admin-token');

function renderUnauthorized() {
  app.innerHTML = `
    <div class="shell section">
      <div class="error">관리자 인증이 필요합니다. 사용자 홈페이지 하단의 회사명을 빠르게 5번 클릭해 숨겨진 로그인 창을 열어주세요.</div>
      <div class="button-row"><a class="button" href="./index.html">사용자 홈페이지로 이동</a></div>
    </div>
  `;
}

function categoryEditor(category) {
  return `
    <div class="category-item" data-id="${category.id}">
      <div class="form-grid">
        <label>Slug<input name="slug" value="${category.slug}" /></label>
        <label>이름<input name="label" value="${category.label}" /></label>
        <label class="full">설명<input name="description" value="${category.description}" /></label>
        <label>순서<input name="sortOrder" type="number" value="${category.sortOrder}" /></label>
        <label class="inline-toggle"><input name="visible" type="checkbox" ${category.visible ? 'checked' : ''} />노출</label>
      </div>
      <div class="actions">
        <button class="button save-category">저장</button>
        <button class="ghost-button delete-category" style="color:#0f172a;border-color:#cbd5e1;background:#fff;">삭제</button>
      </div>
    </div>
  `;
}

function pageOptions(site) {
  return Object.keys(site.pages).map((key) => `<option value="${key}">${key}</option>`).join('');
}

function pageForm(page) {
  return `
    <div class="form-grid">
      <label>제목<input name="title" value="${page.title}" /></label>
      <label>서브타이틀<input name="subtitle" value="${page.subtitle}" /></label>
      <label class="full">강조문구<input name="highlight" value="${page.highlight}" /></label>
      <label class="full">이미지 URL<input name="imageUrl" value="${page.imageUrl}" /></label>
      <label class="full">본문<textarea name="body">${page.body}</textarea></label>
    </div>
  `;
}

async function load() {
  if (!token) {
    renderUnauthorized();
    return;
  }

  try {
    const site = await getAdminConfig(token);
    let selectedPageKey = Object.keys(site.pages).includes('company') ? 'company' : Object.keys(site.pages)[0];

    const render = (message = '', error = '') => {
      const page = site.pages[selectedPageKey];
      app.innerHTML = `
        <div class="admin-layout">
          <aside class="sidebar">
            <h2>${site.companyName} 관리자</h2>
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
              ${message ? `<div class="notice">${message}</div>` : ''}
              ${error ? `<div class="error">${error}</div>` : ''}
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
                ${site.categories.map(categoryEditor).join('')}
              </section>
            </section>

            <section class="editor-card stack">
              <div class="row-head">
                <div>
                  <h2>페이지 내용 편집</h2>
                  <p>선택한 페이지의 문구와 이미지를 수정합니다.</p>
                </div>
                <select id="page-selector">${pageOptions(site)}</select>
              </div>
              <form id="page-form" class="stack">
                ${pageForm(page)}
                <button class="button" type="submit">페이지 저장</button>
              </form>
            </section>
          </main>
        </div>
      `;

      document.querySelector('#page-selector').value = selectedPageKey;
      document.querySelector('#logout').addEventListener('click', () => {
        localStorage.removeItem('admin-token');
        localStorage.removeItem('admin-username');
        window.location.href = './index.html';
      });

      document.querySelector('#create-category-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const formData = new FormData(event.currentTarget);
        try {
          const created = await createCategory(token, {
            slug: formData.get('slug'),
            label: formData.get('label'),
            description: formData.get('description'),
            sortOrder: Number(formData.get('sortOrder')),
            visible: formData.get('visible') === 'on',
          });
          site.categories.push(created);
          site.pages[created.slug] = {
            pageKey: created.slug,
            title: created.label,
            subtitle: created.description,
            body: '새 카테고리 본문을 입력해 주세요.',
            imageUrl: 'https://images.unsplash.com/photo-1520607162513-77705c0f0d4a?auto=format&fit=crop&w=1200&q=80',
            highlight: '새로운 카테고리',
          };
          selectedPageKey = created.slug;
          render('카테고리를 추가했습니다.');
        } catch (err) {
          render('', err.message);
        }
      });

      document.querySelectorAll('.category-item').forEach((item) => {
        const id = Number(item.dataset.id);
        item.querySelector('.save-category').addEventListener('click', async () => {
          try {
            const payload = {
              slug: item.querySelector('[name="slug"]').value.trim(),
              label: item.querySelector('[name="label"]').value.trim(),
              description: item.querySelector('[name="description"]').value.trim(),
              sortOrder: Number(item.querySelector('[name="sortOrder"]').value),
              visible: item.querySelector('[name="visible"]').checked,
            };
            const updated = await updateCategory(token, id, payload);
            const old = site.categories.find((category) => category.id === id);
            if (old && old.slug !== updated.slug) {
              site.pages[updated.slug] = { ...site.pages[old.slug], pageKey: updated.slug };
              delete site.pages[old.slug];
            }
            Object.assign(site.categories.find((category) => category.id === id), updated);
            render('카테고리를 저장했습니다.');
          } catch (err) {
            render('', err.message);
          }
        });

        item.querySelector('.delete-category').addEventListener('click', async () => {
          try {
            await removeCategory(token, id);
            const target = site.categories.find((category) => category.id === id);
            if (target) {
              delete site.pages[target.slug];
            }
            site.categories = site.categories.filter((category) => category.id !== id);
            if (!site.pages[selectedPageKey]) {
              selectedPageKey = Object.keys(site.pages)[0];
            }
            render('카테고리를 삭제했습니다.');
          } catch (err) {
            render('', err.message);
          }
        });
      });

      document.querySelector('#page-selector').addEventListener('change', (event) => {
        selectedPageKey = event.target.value;
        render(message, error);
      });

      document.querySelector('#page-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const formData = new FormData(event.currentTarget);
        try {
          site.pages[selectedPageKey] = await updatePage(token, selectedPageKey, {
            title: formData.get('title'),
            subtitle: formData.get('subtitle'),
            highlight: formData.get('highlight'),
            imageUrl: formData.get('imageUrl'),
            body: formData.get('body'),
          });
          render('페이지 내용을 저장했습니다.');
        } catch (err) {
          render('', err.message);
        }
      });
    };

    render();
  } catch (error) {
    app.innerHTML = `<div class="shell section"><div class="error">관리자 데이터를 불러오지 못했습니다: ${error.message}</div></div>`;
  }
}

load();
