import {cpSync, writeFileSync} from 'node:fs';
const url = new URL(process.env.API_ORIGIN);
if (url.protocol !== 'https:' || url.href !== url.origin + '/') throw Error('Expected HTTPS origin');
cpSync('src/main/resources/static', 'dist', {recursive:true});
writeFileSync('dist/config.js', 'window.apiOrigin = ' + JSON.stringify(url.origin) + ';');
