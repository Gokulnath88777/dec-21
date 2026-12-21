# start from a small imgat the already has the nginx web server
from nginx:alphine
copy nginx.conf /etc/nginx/conf.d/default.conf
copy index.html style.css script.js /usr/share/nginx/html/
expose 80
