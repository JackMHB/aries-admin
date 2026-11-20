import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const distDir = path.resolve(__dirname, '../dist');
const targetDir = path.resolve(__dirname, '../../aries-server/src/main/resources/static/admin');

function copyDir(src, dest) {
  fs.mkdirSync(dest, { recursive: true });
  for (const entry of fs.readdirSync(src, { withFileTypes: true })) {
    const srcPath = path.join(src, entry.name);
    const destPath = path.join(dest, entry.name);
    if (entry.isDirectory()) {
      copyDir(srcPath, destPath);
    } else {
      fs.copyFileSync(srcPath, destPath);
    }
  }
}

if (!fs.existsSync(distDir)) {
  console.error('dist 目录不存在，请先执行 vite build');
  process.exit(1);
}

fs.rmSync(targetDir, { recursive: true, force: true });
copyDir(distDir, targetDir);
console.log(`前端产物已复制到: ${targetDir}`);
