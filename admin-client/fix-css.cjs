const fs = require('fs');
const path = require('path');

const dir = 'E:/subvippro/admin-client/src/views';
const files = fs.readdirSync(dir).filter(f => f.endsWith('.vue'));

files.forEach(file => {
    let filePath = path.join(dir, file);
    let content = fs.readFileSync(filePath, 'utf8');

    // Fix hover and focus
    content = content.replace(/hover:bg-white\/\[0\.02\] backdrop-blur-xl/g, 'hover:bg-white/[0.05]');
    content = content.replace(/focus:bg-white\/\[0\.02\] backdrop-blur-xl/g, 'focus:bg-white/[0.05]');
    
    // Fix any 'bg-white/[0.02] backdrop-blur-xl/60'
    content = content.replace(/bg-white\/\[0\.02\] backdrop-blur-xl\/60/g, 'bg-white/5');
    
    // Check if there are other broken things. Like text colors inside buttons that had bg-white.
    
    fs.writeFileSync(filePath, content, 'utf8');
    console.log('Fixed', file);
});
