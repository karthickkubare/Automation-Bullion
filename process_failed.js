const fs = require('fs');
const input = fs.readFileSync('d:\\work practise\\trade\\failed_testcases_list.txt', 'utf8');
const lines = input.split('\n');

let output = '# Failed Test Cases Summary\n\nThis document lists all the test cases that failed during the execution.\n\n';
let currentModule = '';

for (let line of lines) {
    line = line.trim();
    if (!line) continue;
    
    let parts = line.split('|');
    if (parts.length < 2) continue;
    
    let modulePart = parts[0].replace('Module:', '').trim();
    let rest = parts.slice(1).join('|').trim();
    
    let rowSplit = rest.split(':');
    if (rowSplit.length < 2) continue;
    
    let rowNum = rowSplit[0].replace('Row', '').trim();
    let cols = rowSplit.slice(1).join(':').split('\t');
    
    let extractVal = (idx) => {
        if (idx < cols.length) {
            let val = cols[idx].trim();
            if (val.startsWith('[') && val.endsWith(']')) return val.substring(1, val.length - 1);
            return val;
        }
        return '';
    };
    
    let tcId = extractVal(0);
    let tcDesc = extractVal(1).replace(/\|/g, '\\|');
    let status = extractVal(2);
    let link = extractVal(3);
    let priority = extractVal(4);
    let comment = extractVal(5).replace(/\|/g, '\\|');
    
    if (modulePart !== currentModule) {
        output += `\n## Module: ${modulePart}\n`;
        output += `| TC ID | Row | Priority | Description | Bug Link | Comment |\n`;
        output += `| --- | --- | --- | --- | --- | --- |\n`;
        currentModule = modulePart;
    }
    
    let linkMd = '-';
    if (link && link !== 'EMPTY') {
        if (link.includes('http')) {
            linkMd = `[Link](${link})`;
        } else {
            linkMd = link;
        }
    }
    
    let commentMd = '-';
    if (comment && comment !== 'EMPTY') {
        commentMd = comment;
    }
    
    output += `| ${tcId} | ${rowNum} | ${priority} | ${tcDesc} | ${linkMd} | ${commentMd} |\n`;
}

fs.writeFileSync('C:\\Users\\Logimax\\.gemini\\antigravity\\brain\\b4b3165e-d82f-4485-8181-57e5fc836792\\failed_testcases_report.md', output, 'utf8');
console.log('Done!');
