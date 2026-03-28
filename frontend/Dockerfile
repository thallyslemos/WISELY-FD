# WISELY Library Frontend - Dockerfile
FROM node:20-alpine AS builder

WORKDIR /app

# Copiar arquivos de dependências
COPY package*.json ./

# Instalar dependências
RUN npm ci

# Copiar código fonte
COPY . .

# Build da aplicação
RUN npm run build

# Imagem final (produção)
FROM node:20-alpine AS runner

WORKDIR /app

# Definir ambiente de produção
ENV NODE_ENV=production

# Copiar arquivos necessários do builder
COPY --from=builder /app/package*.json ./
COPY --from=builder /app/.next ./.next
COPY --from=builder /app/public ./public
COPY --from=builder /app/node_modules ./node_modules

# Porta exposta
EXPOSE 3000

# Comando de execução
CMD ["npm", "start"]
