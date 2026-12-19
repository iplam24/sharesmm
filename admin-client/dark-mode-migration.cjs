const fs = require('fs');
const path = require('path');

const dir = 'e:/subvippro/admin-client/src/views';
const files = fs.readdirSync(dir).filter(f => f.endsWith('.vue'));

files.forEach(file => {
    if (file === 'DashboardView.vue' || file === 'SettingsView.vue') return;
    
    let filePath = path.join(dir, file);
    let content = fs.readFileSync(filePath, 'utf8');

    // Make global CSS replacements
    content = content.replace(/bg-white/g, 'bg-white/[0.02] backdrop-blur-xl');
    content = content.replace(/bg-slate-50\/80/g, 'bg-white/5');
    content = content.replace(/bg-slate-50\/50/g, 'bg-black/20');
    content = content.replace(/bg-slate-50/g, 'bg-white/5');
    content = content.replace(/bg-slate-100\/80/g, 'bg-white/10');
    content = content.replace(/bg-slate-100/g, 'bg-white/10');
    content = content.replace(/border-slate-100/g, 'border-white/5');
    content = content.replace(/border-slate-200/g, 'border-white/10');
    
    content = content.replace(/text-slate-800/g, 'text-white');
    content = content.replace(/text-slate-700/g, 'text-white');
    content = content.replace(/text-slate-600/g, 'text-slate-300');
    content = content.replace(/text-slate-500/g, 'text-slate-400');
    content = content.replace(/text-slate-400/g, 'text-slate-500'); // shift down slightly
    
    content = content.replace(/hover:bg-slate-50\/80/g, 'hover:bg-white/10');
    content = content.replace(/hover:bg-slate-50/g, 'hover:bg-white/10');
    content = content.replace(/hover:bg-slate-100/g, 'hover:bg-white/20');
    content = content.replace(/hover:bg-slate-200/g, 'hover:bg-white/20');
    
    content = content.replace(/bg-indigo-50/g, 'bg-indigo-500/20');
    content = content.replace(/bg-red-50/g, 'bg-red-500/20');
    content = content.replace(/bg-emerald-50/g, 'bg-emerald-500/20');
    content = content.replace(/bg-amber-50/g, 'bg-amber-500/20');
    
    content = content.replace(/border-indigo-100/g, 'border-indigo-500/30');
    content = content.replace(/border-red-100/g, 'border-red-500/30');
    content = content.replace(/border-emerald-100/g, 'border-emerald-500/30');
    content = content.replace(/border-amber-100/g, 'border-amber-500/30');

    // Fix some shadows
    content = content.replace(/shadow-sm/g, 'shadow-none');
    content = content.replace(/shadow-lg/g, 'shadow-[0_0_20px_rgba(0,0,0,0.5)]');
    
    fs.writeFileSync(filePath, content, 'utf8');
    console.log('Migrated', file);
});
