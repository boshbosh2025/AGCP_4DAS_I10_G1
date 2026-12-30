# Image Python legere
FROM python:3.12-slim

WORKDIR /app

# Installer les dependances d'abord (mise en cache Docker)
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# Copier le code
COPY app ./app

EXPOSE 8084

# Lancer le serveur (0.0.0.0 = accessible depuis l'exterieur du conteneur)
CMD ["python", "-m", "uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8084"]