const fs = require('fs');
const path = require('path');

const viewsDir = 'd:/code/trae/code3/MoocFrontend/src/views/user';
const files = fs.readdirSync(viewsDir).filter(f => f.endsWith('.vue') && f !== 'UserLayout.vue');

for (const file of files) {
  const filePath = path.join(viewsDir, file);
  let content = fs.readFileSync(filePath, 'utf8');

  // Remove navbar block
  content = content.replace(/\s*<!-- 导航栏 -->\s*<nav class="navbar">[\s\S]*?<\/nav>/, '');
  
  // Remove top-header block. It looks like:
  // <!-- 顶部标题区域 -->
  // <div class="top-header">
  //   <div class="header-container">
  //     <div class="header-logo">
  //       ...
  //     </div>
  //   </div>
  // </div>
  content = content.replace(/\s*<!-- 顶部标题区域 -->\s*<div class="top-header">[\s\S]*?<\/div>\s*<\/div>\s*<\/div>/, '');

  // Remove UserInfoPopover import
  content = content.replace(/import UserInfoPopover from '@\/components\/UserInfoPopover\.vue'[\r\n]*/g, '');
  
  // Remove unused components from imports if any
  // e.g. if UserInfoPopover was imported and used, we just removed it.

  fs.writeFileSync(filePath, content);
  console.log('Processed', file);
}
