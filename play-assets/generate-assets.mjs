import fs from "node:fs/promises";
import path from "node:path";
import { createRequire } from "node:module";
import { fileURLToPath } from "node:url";

const require = createRequire(import.meta.url);
const sharp = require("sharp");

const here = path.dirname(fileURLToPath(import.meta.url));
const outputDirectory = path.join(here, "generated");

const purple = "#5548D9";
const purpleSoft = "#E5DEFF";
const ink = "#24222D";
const muted = "#6B6673";
const surface = "#FFFBFF";
const background = "#F9F7FC";
const outline = "#DDD7E3";

function clockMark(x, y, size, backgroundColor = purple, foregroundColor = "#FFFFFF") {
  const scale = size / 108;
  return `
    <g transform="translate(${x} ${y}) scale(${scale})">
      <rect width="108" height="108" rx="25" fill="${backgroundColor}"/>
      <circle cx="54" cy="54" r="29" fill="${foregroundColor}"/>
      <circle cx="54" cy="54" r="23" fill="${backgroundColor}"/>
      <path d="M51 37h6v18l13-8 3 5-19 11-3-2z" fill="${foregroundColor}"/>
      <rect x="46" y="17" width="16" height="6" rx="2" fill="${foregroundColor}"/>
    </g>`;
}

function iconSvg() {
  return `<svg xmlns="http://www.w3.org/2000/svg" width="512" height="512" viewBox="0 0 512 512">
    <rect width="512" height="512" rx="112" fill="${purple}"/>
    <circle cx="256" cy="264" r="138" fill="#FFFFFF"/>
    <circle cx="256" cy="264" r="108" fill="${purple}"/>
    <path d="M242 184h28v89l67-42 16 24-97 61-14-11z" fill="#FFFFFF"/>
    <rect x="218" y="82" width="76" height="30" rx="9" fill="#FFFFFF"/>
  </svg>`;
}

function featureGraphicSvg() {
  const bars = [88, 138, 108, 182, 230, 196, 286, 246, 328, 374];
  return `<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="500" viewBox="0 0 1024 500">
    <defs>
      <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
        <stop stop-color="#F4F0FF"/>
        <stop offset="1" stop-color="#DED7FF"/>
      </linearGradient>
      <filter id="shadow" x="-30%" y="-30%" width="160%" height="160%">
        <feDropShadow dx="0" dy="18" stdDeviation="18" flood-color="#332A73" flood-opacity="0.18"/>
      </filter>
    </defs>
    <rect width="1024" height="500" fill="url(#bg)"/>
    <circle cx="940" cy="46" r="190" fill="#FFFFFF" opacity="0.42"/>
    <circle cx="728" cy="472" r="185" fill="#CFC5FF" opacity="0.48"/>
    <g filter="url(#shadow)">${clockMark(82, 100, 146)}</g>
    <text x="270" y="177" font-family="Arial, sans-serif" font-size="56" font-weight="700" fill="${ink}">HourSpeed</text>
    <text x="272" y="226" font-family="Arial, sans-serif" font-size="26" fill="${muted}">Make your time visible.</text>
    <text x="84" y="345" font-family="Arial, sans-serif" font-size="24" font-weight="600" fill="${ink}">Track focus. See progress. Keep moving.</text>
    <g transform="translate(650 88) scale(.86)">
      <rect width="354" height="300" rx="34" fill="#FFFFFF" opacity="0.94" filter="url(#shadow)"/>
      <text x="28" y="48" font-family="Arial, sans-serif" font-size="18" font-weight="700" fill="${ink}">YOUR LAST 10 DAYS</text>
      <line x1="28" y1="254" x2="326" y2="254" stroke="${outline}" stroke-width="2"/>
      ${bars.map((height, index) => `<rect x="${32 + index * 29}" y="${254 - height * 0.55}" width="17" height="${height * 0.55}" rx="8" fill="${index === bars.length - 1 ? "#2EAD62" : purple}" opacity="${0.56 + index * 0.04}"/>`).join("")}
      <text x="28" y="282" font-family="Arial, sans-serif" font-size="15" fill="${muted}">Consistency becomes momentum.</text>
    </g>
  </svg>`;
}

function shell(title, eyebrow, subtitle, content, activeTab) {
  const nav = [
    ["Today", "⌂"],
    ["Insights", "▥"],
    ["Activities", "◎"],
    ["History", "≡"],
    ["Account", "●"],
  ];
  return `<svg xmlns="http://www.w3.org/2000/svg" width="1080" height="1920" viewBox="0 0 1080 1920">
    <rect width="1080" height="1920" fill="${background}"/>
    <rect width="1080" height="86" fill="#F0EDF5"/>
    <text x="54" y="56" font-family="Arial, sans-serif" font-size="28" font-weight="700" fill="${ink}">9:41</text>
    <circle cx="938" cy="43" r="8" fill="${ink}" opacity="0.75"/>
    <rect x="960" y="33" width="36" height="20" rx="5" fill="none" stroke="${ink}" stroke-width="3"/>
    <rect x="999" y="38" width="5" height="10" rx="2" fill="${ink}"/>
    <rect x="966" y="39" width="22" height="8" rx="3" fill="${ink}"/>
    <text x="54" y="144" font-family="Arial, sans-serif" font-size="21" font-weight="700" letter-spacing="4" fill="${purple}">${eyebrow}</text>
    <text x="54" y="210" font-family="Arial, sans-serif" font-size="48" font-weight="700" fill="${ink}">${title}</text>
    <text x="54" y="252" font-family="Arial, sans-serif" font-size="25" fill="${muted}">${subtitle}</text>
    <circle cx="997" cy="181" r="29" fill="#FFFFFF" stroke="${outline}" stroke-width="2"/>
    <path d="M985 181a12 12 0 1 1 4 9" fill="none" stroke="${purple}" stroke-width="4" stroke-linecap="round"/>
    <path d="M982 169v12h12" fill="none" stroke="${purple}" stroke-width="4" stroke-linecap="round"/>
    ${content}
    <rect y="1748" width="1080" height="172" fill="#FFFFFF"/>
    <line x1="0" y1="1748" x2="1080" y2="1748" stroke="${outline}" stroke-width="2"/>
    ${nav.map(([label, glyph], index) => {
      const x = 105 + index * 217;
      const active = label === activeTab;
      return `<g><text x="${x}" y="1810" text-anchor="middle" font-family="Arial, sans-serif" font-size="34" font-weight="700" fill="${active ? purple : muted}">${glyph}</text><text x="${x}" y="1851" text-anchor="middle" font-family="Arial, sans-serif" font-size="19" font-weight="${active ? 700 : 500}" fill="${active ? purple : muted}">${label}</text>${active ? `<rect x="${x - 38}" y="1871" width="76" height="6" rx="3" fill="${purple}"/>` : ""}</g>`;
    }).join("")}
  </svg>`;
}

function card(x, y, width, height, radius = 28, fill = surface, stroke = outline) {
  return `<rect x="${x}" y="${y}" width="${width}" height="${height}" rx="${radius}" fill="${fill}" stroke="${stroke}" stroke-width="2"/>`;
}

function todaySvg() {
  const content = `
    ${card(54, 304, 972, 176, 32, purpleSoft, purpleSoft)}
    <circle cx="102" cy="352" r="8" fill="#2EAD62"/>
    <text x="125" y="361" font-family="Arial, sans-serif" font-size="20" font-weight="700" fill="#2D1B8A">FOCUSING NOW</text>
    <text x="92" y="409" font-family="Arial, sans-serif" font-size="28" font-weight="700" fill="#2D1B8A">Japanese</text>
    <text x="92" y="456" font-family="Arial, sans-serif" font-size="44" font-weight="700" fill="#2D1B8A">00:42:18</text>
    <rect x="704" y="376" width="120" height="58" rx="29" fill="#FFFFFF" stroke="${purple}" stroke-width="2"/>
    <text x="738" y="413" font-family="Arial, sans-serif" font-size="19" font-weight="700" fill="${purple}">Pause</text>
    <rect x="842" y="376" width="140" height="58" rx="29" fill="${purple}"/>
    <text x="883" y="413" font-family="Arial, sans-serif" font-size="19" font-weight="700" fill="#FFFFFF">Finish</text>
    <text x="54" y="540" font-family="Arial, sans-serif" font-size="31" font-weight="700" fill="${ink}">Today at a glance</text>
    ${[[54,"Today","1h 48m","+26m"],[302,"This week","8h 32m","+1h 12m"],[550,"This month","31h 06m","+12%"],[798,"Lifetime","246h","184 sessions"]].map(([x,label,value,change]) => `${card(x,574,228,142,24)}<text x="${x+20}" y="610" font-family="Arial, sans-serif" font-size="18" fill="${muted}">${label}</text><text x="${x+20}" y="656" font-family="Arial, sans-serif" font-size="28" font-weight="700" fill="${ink}">${value}</text><text x="${x+20}" y="690" font-family="Arial, sans-serif" font-size="17" fill="#2E8B57">${change}</text>`).join("")}
    <text x="54" y="786" font-family="Arial, sans-serif" font-size="31" font-weight="700" fill="${ink}">Your activities</text>
    <text x="54" y="823" font-family="Arial, sans-serif" font-size="21" fill="${muted}">Choose what you want to focus on next.</text>
    ${[[870,"Japanese","Learning","42m today","#F59E0B","78%"],[1058,"Workout","Health","35m today","#22A06B","58%"],[1246,"Algorithms","Study","31m today","#4C7DFF","44%"],[1434,"Project work","Work","0m today","#A855F7","12%"]].map(([y,name,category,time,color,percent]) => `${card(54,y,972,154,26)}<circle cx="122" cy="${y+77}" r="40" fill="${color}" opacity="0.16"/><circle cx="122" cy="${y+77}" r="15" fill="${color}"/><text x="188" y="${y+59}" font-family="Arial, sans-serif" font-size="27" font-weight="700" fill="${ink}">${name}</text><text x="188" y="${y+94}" font-family="Arial, sans-serif" font-size="19" fill="${muted}">${time} · ${category}</text><rect x="188" y="${y+113}" width="560" height="10" rx="5" fill="#ECE8F0"/><rect x="188" y="${y+113}" width="${Math.round(560*parseInt(percent)/100)}" height="10" rx="5" fill="${color}"/><circle cx="938" cy="${y+77}" r="34" fill="${purple}"/><path d="M930 ${y+59}l25 18-25 18z" fill="#FFFFFF"/>`).join("")}
  `;
  return shell("Hello, Ricky", "TODAY", "One focused session at a time.", content, "Today");
}

function insightsSvg() {
  const values = [34,52,40,72,58,82,66,94,76,112,88,128,104,146];
  const content = `
    ${[[304,"Today vs yesterday","1h 48m","+26m"],[462,"This week vs last week","8h 32m","+1h 12m"],[620,"This month vs last month","31h 06m","+3h 24m"]].map(([y,label,value,change]) => `${card(54,y,972,130,26)}<text x="84" y="${y+43}" font-family="Arial, sans-serif" font-size="20" fill="${muted}">${label}</text><text x="84" y="${y+92}" font-family="Arial, sans-serif" font-size="32" font-weight="700" fill="${ink}">${value}</text><rect x="820" y="${y+38}" width="162" height="56" rx="28" fill="#E2F4E8"/><text x="860" y="${y+74}" font-family="Arial, sans-serif" font-size="19" font-weight="700" fill="#237A48">${change}</text>`).join("")}
    ${card(54,808,972,476,32)}
    <text x="88" y="862" font-family="Arial, sans-serif" font-size="30" font-weight="700" fill="${ink}">Last 14 days</text>
    <text x="88" y="900" font-family="Arial, sans-serif" font-size="20" fill="${muted}">Daily tracked time</text>
    <line x1="88" y1="1198" x2="988" y2="1198" stroke="${outline}" stroke-width="2"/>
    ${values.map((v,i)=>`<rect x="${98+i*62}" y="${1198-v*1.75}" width="36" height="${v*1.75}" rx="10" fill="${i===values.length-1 ? "#2EAD62" : purple}" opacity="${0.45+i*0.035}"/>`).join("")}
    <text x="88" y="1245" font-family="Arial, sans-serif" font-size="18" fill="${muted}">Aug 3</text>
    <text x="924" y="1245" font-family="Arial, sans-serif" font-size="18" fill="${muted}">Today</text>
    <text x="54" y="1358" font-family="Arial, sans-serif" font-size="31" font-weight="700" fill="${ink}">By activity</text>
    ${[[1400,"Japanese","102h 18m","42m today","#F59E0B"],[1518,"Workout","61h 24m","35m today","#22A06B"],[1636,"Algorithms","48h 12m","31m today","#4C7DFF"]].map(([y,name,total,today,color]) => `${card(54,y,972,98,22)}<circle cx="92" cy="${y+49}" r="9" fill="${color}"/><text x="120" y="${y+42}" font-family="Arial, sans-serif" font-size="24" font-weight="700" fill="${ink}">${name}</text><text x="120" y="${y+72}" font-family="Arial, sans-serif" font-size="17" fill="${muted}">${today}</text><text x="858" y="${y+58}" font-family="Arial, sans-serif" font-size="23" font-weight="700" fill="${ink}">${total}</text>`).join("")}
  `;
  return shell("Your progress", "INSIGHTS", "Patterns are more useful than perfect days.", content, "Insights");
}

function activitiesSvg() {
  const content = `
    <text x="54" y="332" font-family="Arial, sans-serif" font-size="22" fill="${muted}">Build a list that reflects what matters to you.</text>
    ${[[390,"Japanese","Learning · 30 min / day","#F59E0B","あ"],[564,"Workout","Fitness · 90 min / week","#22A06B","✦"],[738,"Algorithms","Computer science · 45 min / day","#4C7DFF","{}"],[912,"Project work","Work · 8 hours / week","#A855F7","⌘"],[1086,"Reading","Personal · 20 min / day","#EF5DA8","A"]].map(([y,name,detail,color,glyph])=>`${card(54,y,972,144,26)}<circle cx="126" cy="${y+72}" r="42" fill="${color}" opacity="0.16"/><text x="126" y="${y+83}" text-anchor="middle" font-family="Arial, sans-serif" font-size="28" font-weight="700" fill="${color}">${glyph}</text><text x="196" y="${y+61}" font-family="Arial, sans-serif" font-size="28" font-weight="700" fill="${ink}">${name}</text><text x="196" y="${y+99}" font-family="Arial, sans-serif" font-size="19" fill="${muted}">${detail}</text><text x="908" y="${y+82}" font-family="Arial, sans-serif" font-size="31" fill="${muted}">✎  ⌁</text>`).join("")}
    ${card(54,1298,972,240,30,purpleSoft,purpleSoft)}
    <text x="88" y="1352" font-family="Arial, sans-serif" font-size="27" font-weight="700" fill="#2D1B8A">Make time for anything</text>
    <text x="88" y="1395" font-family="Arial, sans-serif" font-size="21" fill="#554A70">Languages, exercise, subjects, hobbies, and deep work all belong here.</text>
    <rect x="88" y="1440" width="222" height="58" rx="29" fill="${purple}"/>
    <text x="126" y="1478" font-family="Arial, sans-serif" font-size="20" font-weight="700" fill="#FFFFFF">+ Add activity</text>
    <circle cx="946" cy="1642" r="58" fill="${purple}"/>
    <path d="M946 1614v56M918 1642h56" stroke="#FFFFFF" stroke-width="8" stroke-linecap="round"/>
  `;
  return shell("What matters to you", "ACTIVITIES", "Add, edit, archive, and restore in seconds.", content, "Activities");
}

async function render(name, svg, width, height) {
  await sharp(Buffer.from(svg)).resize(width, height).png({ compressionLevel: 9 }).toFile(path.join(outputDirectory, name));
}

await fs.mkdir(outputDirectory, { recursive: true });
await Promise.all([
  render("hourspeed-icon-512.png", iconSvg(), 512, 512),
  render("hourspeed-feature-graphic-1024x500.png", featureGraphicSvg(), 1024, 500),
  render("hourspeed-phone-today-1080x1920.png", todaySvg(), 1080, 1920),
  render("hourspeed-phone-insights-1080x1920.png", insightsSvg(), 1080, 1920),
  render("hourspeed-phone-activities-1080x1920.png", activitiesSvg(), 1080, 1920),
]);

console.log(`Generated Play Store assets in ${outputDirectory}`);
