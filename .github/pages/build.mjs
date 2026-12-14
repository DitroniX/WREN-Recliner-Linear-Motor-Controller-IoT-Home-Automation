import { createHash } from 'node:crypto';
import { copyFile, cp, mkdir, readdir, readFile, writeFile } from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { Marked } from 'marked';

const [wikiDir, siteDir] = process.argv.slice(2);
const repo = 'DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation';
const repoUrl = `https://github.com/${repo}`;
const legacySiteUrl = `https://ditronix.github.io/${repo.split('/')[1]}/`;
const siteUrl = process.env.WREN_SITE_URL ?? legacySiteUrl;
const wikiUrl = `${repoUrl}/wiki/`;
const wikiImageUrl = `https://raw.githubusercontent.com/wiki/${repo}/`;
const rawRepoImageUrl = `https://raw.githubusercontent.com/${repo}/main/`;
const repoImageUrls = [`${repoUrl}/blob/main/`, rawRepoImageUrl];
const repoRoot = fileURLToPath(new URL('../../', import.meta.url));
const repoImages = new Map();
const firmwareFiles = new Map();
const brochure = 'WREN-C5-Product-Overview';
const pdf = `${brochure}.pdf`;
const escape = (value) => value.replace(/[&<>"']/g, (char) => ({
  '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;',
})[char]);

const entries = await readdir(wikiDir, { withFileTypes: true });
const pages = new Map(entries
  .filter((entry) => entry.isFile() && entry.name.endsWith('.md') && !entry.name.startsWith('_'))
  .map((entry) => {
    const slug = entry.name.slice(0, -3);
    return [slug, slug === 'Home' ? 'documentation' : encodeURIComponent(slug)];
  }));

if (!pages.has('Home') || !pages.has(brochure)) {
  throw new Error('The Wiki home page or product overview could not be found.');
}

function localLink(href) {
  const firmwareSource = [repoUrl + '/raw/main/', repoUrl + '/blob/main/', rawRepoImageUrl]
    .find((prefix) => href.startsWith(prefix));
  if (firmwareSource) {
    try {
      const file = decodeURIComponent(new URL(href).pathname.slice(new URL(firmwareSource).pathname.length));
      if (firmwareFiles.has(file)) return firmwareFiles.get(file);
    } catch {
      // Keep malformed or unrelated links at their source.
    }
  }
  if (href.includes(`/docs/${pdf}`) && (href.startsWith(repoUrl) || href.startsWith('https://raw.githubusercontent.com/'))) return pdf;
  if (href.startsWith(wikiImageUrl)) return href.slice(wikiImageUrl.length);
  const publicPage = URL.parse(href, siteUrl);
  if (publicPage && [siteUrl, legacySiteUrl].some((root) => publicPage.href.startsWith(root)) && /\.html$/i.test(publicPage.pathname)) {
    const slug = publicPage.pathname.slice(new URL(siteUrl).pathname.length, -5);
    if (slug === 'sitemap' || [...pages.values()].includes(slug)) {
      return slug + publicPage.search + publicPage.hash;
    }
  }
  const legacy = URL.parse(href);
  if (legacy && /^(?:www\.)?ditronix\.net$/i.test(legacy.hostname)) {
    if (/^\/pages\/github\/?$/i.test(legacy.pathname)) return '/repositories' + legacy.search + legacy.hash;
    if (/^\/pages\/github-documentation\/?$/i.test(legacy.pathname)) return '/' + legacy.search + legacy.hash;
  }
  const [page, ...anchor] = (href.startsWith(wikiUrl) ? href.slice(wikiUrl.length) : href).split('#');
  if (page === `${repoUrl}/wiki`) return 'documentation';
  if (page === '') return href;
  if (/^(?:https?:|mailto:|\/)/.test(page)) return href;
  const slug = decodeURI(page).replace(/^\.\//, '').replace(/\.(?:md|html)$/, '').replaceAll(' ', '-');
  const target = pages.get(slug);
  return target ? [target, ...anchor].join('#') : href;
}

function localRepoImage(href) {
  const sameRepoPrefix = repoImageUrls.find((candidate) => href.startsWith(candidate));
  const otherRepo = href.match(/^https:\/\/github\.com\/DitroniX\/([\w.-]+)\/blob\/main\//);
  const prefix = sameRepoPrefix ?? otherRepo?.[0];
  if (!prefix) return localLink(href);
  const url = new URL(href);
  const fileParts = url.href.slice(prefix.length).split(/[?#]/, 1)[0].split('/').map(decodeURIComponent);
  if (fileParts.some((part) => !part || part === '.' || part === '..' || /[\\/:]/.test(part))) {
    throw new Error(`Invalid repository image path: ${href}`);
  }
  if (!/\.(?:png|jpe?g|gif|webp|svg|avif|ico)$/i.test(fileParts.at(-1))) return href;

  const encoded = fileParts.map(encodeURIComponent).join('/');
  const external = !sameRepoPrefix;
  const source = external
    ? new URL(`https://raw.githubusercontent.com/DitroniX/${otherRepo[1]}/main/${encoded}`)
    : path.join(repoRoot, ...fileParts);
  const directory = external ? `repo-images/${otherRepo[1]}` : 'repo-images';
  const relative = path.posix.join(directory, ...fileParts);
  repoImages.set(relative, source);
  return `${directory}/${encoded}${url.hash}`;
}

function openExternalLinksInNewTabs(html) {
  return html.replace(/<a\b[^>]*>/gi, (tag) => {
    if (/\sdownload(?:\s|=|>)/i.test(tag)) return tag;
    const href = tag.match(/\bhref\s*=\s*(?:"([^"]+)"|'([^']+)'|([^\s>]+))/i);
    if (!href) return tag;

    const url = URL.parse(href[1] ?? href[2] ?? href[3], siteUrl);
    if (!url || !['https:', 'http:'].includes(url.protocol) || ['ditronix.github.io', 'docs.ditronix.net'].includes(url.hostname)) return tag;

    const link = tag.replace(/\s+(?:target|rel)\s*=\s*(?:"[^"]*"|'[^']*'|[^\s>]+)/gi, '');
    return `${link.slice(0, -1)} target="_blank" rel="noopener">`;
  });
}

function layoutDocumentationTables(html) {
  return html.replace(/<table\b[^>]*>[\s\S]*?<\/table>/gi, (table) => {
    const head = table.match(/<thead>\s*<tr>([\s\S]*?)<\/tr>\s*<\/thead>/i);
    const labels = [...(head?.[1] ?? '').matchAll(/<th\b[^>]*>([\s\S]*?)<\/th>/gi)]
      .map(([, text]) => text.replace(/<br\s*\/?>/gi, ' ').replace(/<[^>]*>/g, '').trim());
    const example = /^Example or folder$/i.test(labels[0] ?? '');
    const body = table.match(/<tbody>([\s\S]*?)<\/tbody>/i);
    const rows = [...(body?.[1] ?? '').matchAll(/<tr>([\s\S]*?)<\/tr>/gi)];
    const stack = labels.length >= 4 && labels.every(Boolean) && rows.length > 0
      && !/\b(?:rowspan|colspan|role)\s*=/i.test(table)
      && rows.every(([, row]) => [...row.matchAll(/<td\b/gi)].length === labels.length);
    if (stack) {
      table = table.replace(body[0], (section) => section.replace(/<tr>([\s\S]*?)<\/tr>/gi, (_, row) => {
        let column = 0;
        return '<tr role="row">' + row.replace(/<td\b([^>]*)>/gi, (_, attributes) =>
          '<td role="cell"' + attributes + '><span class="wiki-table-label" aria-hidden="true">'
          + labels[column++] + '</span>') + '</tr>';
      })).replace('<tbody>', '<tbody role="rowgroup">')
        .replace('<thead>', '<thead role="rowgroup">')
        .replace(/<thead role="rowgroup">\s*<tr>/i, '<thead role="rowgroup"><tr role="row">')
        .replace(/<th(?=\s|>)/gi, '<th role="columnheader"')
        .replace(/<table(?=\s|>)/i, '<table role="table"');
    }
    return '<div class="wiki-table' + (stack ? ' wiki-table-stack' : example ? ' wiki-example-table' : '') + '">' + table + '</div>';
  });
}

const markdown = new Marked({ gfm: true });
markdown.use({
  walkTokens(token) {
    if (token.type === 'link' || token.type === 'image') token.href = localLink(token.href);
  },
  hooks: {
    postprocess(html) {
      const withLocalImages = html.replace(
        /(<img\b[^>]*?\bsrc\s*=\s*)(["'])([^"']+)\2/gi,
        (match, attribute, quote, href) => `${attribute}${quote}${localRepoImage(href)}${quote}`,
      );
      return withLocalImages.replace(/<a href="(downloads\/[^"]+\.bin)">/gi, '<a href="$1" download>')
        .replace(/<(\/?)h([1-6])\b[^>]*>([^]*?)<\/h\2>/g, (match, closing, level, text) => {
        const plain = text.replace(/<[^>]*>/g, '');
        const id = plain.toLowerCase().replace(/[^\p{L}\p{N}_ -]/gu, '').replaceAll(' ', '-');
        return `<h${level} id="${escape(id)}">${text}</h${level}>`;
      });
    },
  },
});

await mkdir(siteDir, { recursive: true });
for (const folder of ['WREN C5 BLE Demo', 'WREN C5 Home']) {
  const source = path.join(repoRoot, 'Code', folder);
  for (const entry of await readdir(source, { recursive: true, withFileTypes: true })) {
    if (!entry.isFile() || !/\.bin$/i.test(entry.name)) continue;
    const file = path.join(entry.parentPath, entry.name);
    const relative = path.relative(repoRoot, file).split(path.sep).join('/');
    const target = path.join(siteDir, 'downloads', relative);
    await mkdir(path.dirname(target), { recursive: true });
    await copyFile(file, target);
    firmwareFiles.set(relative, 'downloads/' + relative.split('/').map(encodeURIComponent).join('/'));
  }
}
await cp(path.join(wikiDir, 'images'), path.join(siteDir, 'images'), { recursive: true });
await copyFile(new URL(`../../docs/${pdf}`, import.meta.url), path.join(siteDir, pdf));
const stylesheet = await readFile(new URL('./style.css', import.meta.url));
const stylesheetVersion = createHash('sha256').update(stylesheet).digest('hex').slice(0, 12);
await writeFile(path.join(siteDir, 'style.css'), stylesheet);
const brochureSource = new URL('../../docs/brochure/', import.meta.url);
await cp(brochureSource, path.join(siteDir, 'brochure'), {
  recursive: true,
  filter: (source) => path.basename(source) !== 'article.html',
});

const sitemap = [siteUrl, siteUrl + pdf, siteUrl + 'sitemap'];
const pageLinks = [];
const searchPages = [];

function indexPage(title, url, html) {
  const text = html
    .replace(/<(?:script|style)\b[^>]*>[\s\S]*?<\/(?:script|style)>/gi, ' ')
    .replace(/<[^>]+>/g, ' ')
    .replace(/&(?:amp|lt|gt|quot|nbsp|#39|#x27);/gi, (entity) => ({
      '&amp;': '&', '&lt;': '<', '&gt;': '>', '&quot;': '"', '&nbsp;': ' ', '&#39;': "'", '&#x27;': "'",
    })[entity.toLowerCase()])
    .replace(/\s+/g, ' ')
    .trim();
  searchPages.push({ title, url, text });
}

function pageShell(title, description, canonical, content, { brochureStyles = '', printable = false } = {}) {
  const overviewLink = brochureStyles
    ? '<a href="/" aria-label="Docs Home">Home</a><a href="documentation">Wiki</a>'
    : '<a class="project-brand" href="./" aria-label="WREN C5 overview"><img src="brochure/wren-logo.png" alt="WREN C5"></a>';
  const printAssets = printable
    ? '<link rel="stylesheet" href="/assets/document-print.css?v=page-url"><script src="/assets/document-print.js" defer></script>'
    : '';
  const theme = '<ditronix-theme></ditronix-theme>';
  const controls = printable
    ? '<div class="document-tools"><button class="document-print" type="button">Print</button>' + theme + '</div>'
    : theme;
  return `<!doctype html>
<html lang="en-GB"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>${escape(title)} | DitroniX</title><meta name="description" content="${escape(description)}">
<link rel="canonical" href="${escape(canonical)}"><link rel="stylesheet" href="style.css?v=${stylesheetVersion}">${brochureStyles}${printAssets}
<link rel="stylesheet" href="/assets/ditronix-theme.css?v=purple-links"><script src="/assets/ditronix-theme.js"></script></head>
<body><header class="site-header"><nav aria-label="Project navigation">
<a class="site-logo" href="/" aria-label="DitroniX Documentation home"><img src="/ditronix-logo.png" alt="DitroniX"></a>${overviewLink}
<a href="documentation#all-guides">All guides</a><a href="${pdf}" target="_blank" rel="noopener">Download A4 PDF</a>${controls}</nav></header>
${content}
<ditronix-footer></ditronix-footer><script src="/assets/ditronix-footer.js?v=files-nav" defer></script>
</body></html>\n`;
}

const article = await readFile(new URL('article.html', brochureSource), 'utf8');
indexPage('Product Overview — WREN C5', siteUrl, article);
const illustratedPage = openExternalLinksInNewTabs(pageShell(
  'WREN C5 Product Overview',
  'Explore the DitroniX WREN C5 linear motor controller, board photos, setup guides and printable A4 brochure.',
  siteUrl,
  `<main class="brochure-main">${article}
<section class="brochure-guides" aria-labelledby="wren-guides">
<h2 id="wren-guides">Documentation</h2>
<ul><li><a href="documentation#all-guides">Browse all WREN C5 guides</a></li>
<li><a href="Electric-Recliner-Chair-Connector">Recliner connector and wiring</a></li>
<li><a href="WREN-C5-Home">WREN C5 Home setup</a></li>
<li><a href="Home-Assistant-and-ESPHome">Home Assistant and ESPHome</a></li></ul>
</section></main>`,
  { brochureStyles: '<link rel="stylesheet" href="brochure/brochure.css">' },
));
await writeFile(path.join(siteDir, 'index.html'), openExternalLinksInNewTabs(illustratedPage));
await writeFile(path.join(siteDir, `${brochure}.html`), openExternalLinksInNewTabs(illustratedPage));

const guideLinks = [...pages]
  .filter(([name]) => name !== 'Home' && name !== brochure)
  .map(([name, href]) => ({ name, href, label: name.replaceAll('-', ' ') }));
guideLinks.push({ name: brochure, href: brochure, label: 'Product overview and brochure' });
guideLinks.sort((a, b) => a.label.localeCompare(b.label, 'en-GB'));

for (const [slug, href] of pages) {
  if (slug === brochure) continue;
  const source = await readFile(path.join(wikiDir, `${slug}.md`), 'utf8');
  const title = source.match(/^# (.+)$/m)?.[1].trim() ?? slug.replaceAll('-', ' ');
  const description = source.split(/\r?\n\r?\n/).find((p) => /^\w/.test(p))?.replace(/\[([^\]]+)\]\([^)]+\)/g, '$1').slice(0, 155) ?? `${title} for the DitroniX WREN C5.`;
  const url = new URL(href, siteUrl).href;
  const body = await markdown.parse(/^# /m.test(source) ? source : `# ${title}\n\n${source}`);
  indexPage(slug === 'Home' ? 'WREN C5 documentation' : title, url, body);
  const guideList = `<aside aria-label="WREN C5 Wiki pages"><details id="all-guides" open><summary>All WREN C5 guides</summary>
<ul><li><a href="documentation"${slug === 'Home' ? ' aria-current="page"' : ''}>Wiki Home</a></li>
${guideLinks.map(({ name, href, label }) => `<li><a href="${escape(href)}"${name === slug ? ' aria-current="page"' : ''}>${escape(label)}</a></li>`).join('\n')}
</ul>
<p><a href="${wikiUrl}Home">GitHub Wiki</a></p></details></aside>`;
  const html = pageShell(title, description, url, `<main class="wiki-layout">${guideList}<article>${layoutDocumentationTables(body)}
<footer class="document-source-footer"><p><a href="${repoUrl}">GitHub project</a> · <a href="${wikiUrl}${encodeURIComponent(slug)}">Wiki source</a></p></footer></article>
<footer class="document-print-footer" hidden><a href="${escape(url)}">${escape(url)}</a><a href="https://ditronix.net/">ditronix.net</a></footer></main>`, { printable: true });
  const filename = slug === 'Home' ? 'documentation.html' : `${slug}.html`;
  await writeFile(path.join(siteDir, filename), openExternalLinksInNewTabs(html));
  sitemap.push(url);
  pageLinks.push({ title, href });
}
for (const [relative, source] of repoImages) {
  const destination = path.join(siteDir, relative);
  await mkdir(path.dirname(destination), { recursive: true });
  if (source instanceof URL) {
    const response = await fetch(source, { signal: AbortSignal.timeout(30_000) });
    if (!response.ok || !response.headers.get('content-type')?.startsWith('image/')) {
      throw new Error(`Could not download repository image ${source}: HTTP ${response.status}`);
    }
    await writeFile(destination, Buffer.from(await response.arrayBuffer()));
  } else {
    await copyFile(source, destination);
  }
}
pageLinks.sort((a, b) => a.title.localeCompare(b.title, 'en-GB'));
await writeFile(path.join(siteDir, 'sitemap.html'), openExternalLinksInNewTabs(pageShell(
  'WREN C5 Sitemap', 'Browse all WREN C5 documentation and brochure links.', siteUrl + 'sitemap',
  `<main><h1>WREN C5 Sitemap</h1><ul><li><a href="./">Product overview</a></li>
<li><a href="${pdf}">A4 brochure PDF</a></li>
${pageLinks.map(({ title, href }) => `<li><a href="${escape(href)}">${escape(title)}</a></li>`).join('\n')}
</ul><p><a href="sitemap.xml">XML sitemap</a></p></main>`,
)));
await writeFile(path.join(siteDir, 'sitemap.xml'),
  `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${sitemap.map((url) => `  <url><loc>${escape(url)}</loc></url>`).join('\n')}\n</urlset>\n`);
await writeFile(path.join(siteDir, 'search-index.json'), JSON.stringify({ project: 'WREN C5', pages: searchPages }));
console.log(`Built ${pages.size} WREN Wiki pages and the brochure PDF.`);

