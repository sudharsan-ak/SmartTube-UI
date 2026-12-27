// Writes the update feed the app reads: node make-update-json.js <repo> <tag> <versionName> <versionCode> <changelog> <outFile>
const fs = require('fs');
const [repo, tag, versionName, versionCode, changelog, out] = process.argv.slice(2);
const url = abi => `https://github.com/${repo}/releases/download/${tag}/SmartTube_UI_stable_${tag}_${abi}.apk`;
const pkg = { downloadUrlList: [url('universal')] };
for (const abi of ['arm64-v8a', 'armeabi-v7a', 'x86']) pkg[`downloadUrlList_${abi}`] = [url(abi)];
fs.writeFileSync(out, JSON.stringify({
  package: pkg,
  [versionName]: { versionCode: Number(versionCode), changelog: changelog.split('\n').filter(Boolean) },
}, null, 2) + '\n');
