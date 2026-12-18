# Скачивает библиотеки и шрифты внутрь APK, чтобы приложение работало без интернета
import re, os, urllib.request as u
from urllib.parse import urljoin
A='app/src/main/assets/'
def get(url):
    return u.urlopen(u.Request(url,headers={'User-Agent':'Mozilla/5.0 Chrome/120'}),timeout=60).read()
def save(name,data):
    open(A+name,'wb').write(data)
html=open(A+'index.html',encoding='utf-8').read()
for url,name in [('https://cdn.tailwindcss.com','tailwind.js'),
                 ('https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js','chart.js')]:
    save(name,get(url)); html=html.replace(f'src="{url}"',f'src="{name}"')
n=0
for url,name in [(x,'fonts.css' if 'googleapis' in x else 'icons.css') for x in re.findall(r'href="(https://[^"]+(?:css2\?|\.css)[^"]*)"',html)]:
    css=get(url.replace('&amp;','&')).decode()
    for ref in set(re.findall(r'url\(([^)]+)\)',css)):
        clean=ref.strip('\'"')
        if clean.startswith('data:'): continue
        n+=1; fn=f'font{n}'+os.path.splitext(clean)[1]
        save(fn,get(urljoin(url,clean))); css=css.replace(ref,fn)
    save(name,css.encode()); html=html.replace(url,name)
open(A+'index.html','w',encoding='utf-8').write(html)
