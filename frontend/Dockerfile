# =========================================
# STAGE 1 : BUILD the React app with Node
# =========================================
FROM node:24-slim AS build

# Work inside the /app folder
WORKDIR /app

# Copy package files first and install libraries.
# Docker remembers this step, so next builds are faster
# (if package.json is not changed, no re-install).
COPY package*.json ./
RUN npm install

# Now copy all our source code and build
COPY . .
RUN npm run build


# =========================================
# STAGE 2 : SERVE the built files with nginx
# =========================================
FROM nginx:alpine

# Our own nginx settings (we create this file in Step 3)
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Take only the built files (dist folder) from stage 1
COPY --from=build /app/dist /usr/share/nginx/html

# nginx listens on port 80 inside the container
EXPOSE 80

# nginx starts automatically with the base image