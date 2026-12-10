import { copyFile, cp, mkdir, readdir, readFile, writeFile } from 'node:fs/promises';
import path from 'node:path';
import { Marked } from 'marked';

const [wikiDir, siteDir] = process.argv.slice(2);
const repo = 'DitroniX/WREN-Recliner-Linear-Motor-Controller-IoT-Home-Automation';
const repoUrl = `https://github.com/${repo}`;
const siteUrl = `https://ditronix.github.io/${repo.split('/')[1]}/`;
const wikiUrl = `${repoUrl}/wiki/`;
const wikiImageUrl = `https://raw.githubusercontent.com/wiki/${repo}/`;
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
    return [slug, slug === 'Home' ? './' : `${encodeURIComponent(slug)}.html`];
  }));

if (!pages.has('Home') || !pages.has(brochure)) {
  throw new Error('The Wiki home page or product overview could not be found.');
}

function localLink(href) {
  if (href.includes(`/docs/${pdf}`) && (href.startsWith(repoUrl) || href.startsWith('https://raw.githubusercontent.com/'))) return pdf;
  if (href.startsWith(wikiImageUrl)) return href.slice(wikiImageUrl.length);
  const [page, ...anchor] = (href.startsWith(wikiUrl) ? href.slice(wikiUrl.length) : href).split('#');
  if (page === `${repoUrl}/wiki` || page === '') return anchor.length && page === '' ? href : './';
  if (/^(?:https?:|mailto:|\/)/.test(page)) return href;
  const slug = decodeURI(page).replace(/^\.\//, '').replace(/\.md$/, '').replaceAll(' ', '-');
  const target = pages.get(slug);
  return target ? [target, ...anchor].join('#') : href;
}

function openExternalLinksInNewTabs(html) {
  return html.replace(/<a\b[^>]*>/gi, (tag) => {
    const href = tag.match(/\bhref\s*=\s*(?:"([^"]+)"|'([^']+)'|([^\s>]+))/i);
    if (!href) return tag;

    const url = URL.parse(href[1] ?? href[2] ?? href[3], siteUrl);
    if (!url || !['https:', 'http:'].includes(url.protocol) || url.origin === new URL(siteUrl).origin) return tag;

    const link = tag.replace(/\s+(?:target|rel)\s*=\s*(?:"[^"]*"|'[^']*'|[^\s>]+)/gi, '');
    return `${link.slice(0, -1)} target="_blank" rel="noopener">`;
  });
}

const markdown = new Marked({ gfm: true });
markdown.use({
  walkTokens(token) {
    if (token.type === 'link' || token.type === 'image') token.href = localLink(token.href);
  },
  hooks: {
    postprocess(html) {
      return html.replace(/<(\/?)h([1-6])\b[^>]*>([^]*?)<\/h\2>/g, (match, closing, level, text) => {
        const plain = text.replace(/<[^>]*>/g, '');
        const id = plain.toLowerCase().replace(/[^\p{L}\p{N}_ -]/gu, '').replaceAll(' ', '-');
        return `<h${level} id="${escape(id)}">${text}</h${level}>`;
      });
    },
  },
});

await mkdir(siteDir, { recursive: true });
await cp(path.join(wikiDir, 'images'), path.join(siteDir, 'images'), { recursive: true });
await copyFile(new URL(`../../docs/${pdf}`, import.meta.url), path.join(siteDir, pdf));
await copyFile(new URL('./style.css', import.meta.url), path.join(siteDir, 'style.css'));

const sitemap = [siteUrl + pdf];
for (const [slug, href] of pages) {
  const source = await readFile(path.join(wikiDir, `${slug}.md`), 'utf8');
  const title = source.match(/^# (.+)$/m)?.[1].trim() ?? slug.replaceAll('-', ' ');
  const description = source.split(/\r?\n\r?\n/).find((p) => /^\w/.test(p))?.replace(/\[([^\]]+)\]\([^)]+\)/g, '$1').slice(0, 155) ?? `${title} for the DitroniX WREN C5.`;
  const url = new URL(href, siteUrl).href;
  const body = await markdown.parse(/^# /m.test(source) ? source : `# ${title}\n\n${source}`);
  const html = `<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>${escape(title)} | DitroniX</title><meta name="description" content="${escape(description)}">
<link rel="canonical" href="${escape(url)}"><link rel="stylesheet" href="style.css"></head>
<body><header><nav aria-label="Project navigation"><a href="./">WREN C5 documentation</a>
<a href="${pages.get(brochure)}">Brochure</a><a href="${pdf}">Download A4 PDF</a></nav></header>
<main>${body}</main><footer><a href="https://ditronix.net/">DitroniX</a> · <a href="${repoUrl}">GitHub project</a> · <a href="${wikiUrl}${encodeURIComponent(slug)}">Wiki source</a></footer></body></html>\n`;
  const filename = slug === 'Home' ? 'index.html' : `${slug}.html`;
  await writeFile(path.join(siteDir, filename), openExternalLinksInNewTabs(html));
  sitemap.push(url);
}
await writeFile(path.join(siteDir, 'sitemap.xml'),
  `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${sitemap.map((url) => `  <url><loc>${escape(url)}</loc></url>`).join('\n')}\n</urlset>\n`);
console.log(`Built ${pages.size} WREN Wiki pages and the brochure PDF.`);
