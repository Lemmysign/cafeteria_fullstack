FROM node:lts-alpine

# Install serve for local serving
RUN npm install -g serve

# Set the working directory
WORKDIR /app


ARG VITE_API_BASE_URL
ENV VITE_API_BASE_URL=${VITE_API_BASE_URL}

# Copy package.json and package-lock.json to install dependencies
COPY package*.json ./

# Install dependencies
RUN npm install

# Copy the rest of the application code
COPY . .

# Build the app for production
RUN npm run build

# Serve the app using serve on port 3000
CMD ["serve", "-s", "dist", "-l", "3000"]