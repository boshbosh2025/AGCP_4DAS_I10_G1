"""Publication de l'evenement ClusteringCompleted sur RabbitMQ (communication asynchrone MS4 -> MS3)."""
import json
import logging
import os
import uuid
from datetime import datetime, timezone
from typing import Optional

import pika

from app.schemas import ClusteringResult

log = logging.getLogger("ml.messaging")

# vhost par defaut "/" -> encode en %2F dans l'URL
RABBITMQ_URL = os.getenv("RABBITMQ_URL", "amqp://agcp:agcp@localhost:5672/%2F")
EXCHANGE = "agcp.events"                     # le meme exchange que MS3 (topic, durable)
ROUTING_KEY = "clustering.completed"


def publish_clustering_completed(result: ClusteringResult, request_id: Optional[str]) -> None:
    """Annonce "un clustering est termine". Si RabbitMQ est arrete, on journalise sans bloquer la reponse."""
    event = {
        "eventId": str(uuid.uuid4()),        # unique : permet au consommateur d'ignorer un doublon
        "eventType": "ClusteringCompleted",
        "occurredAt": datetime.now(timezone.utc).isoformat(),
        "requestId": request_id,             # id de la demande dans MS3 (GroupingRequest)
        "runId": result.runId,
        "strategy": result.strategy.value,
        "globalScore": result.globalScore,
        "groups": [g.model_dump() for g in result.groups],
    }
    try:
        params = pika.URLParameters(RABBITMQ_URL)
        params.socket_timeout = 2            # RabbitMQ arrete : echouer vite
        params.connection_attempts = 1
        connection = pika.BlockingConnection(params)
        channel = connection.channel()
        channel.exchange_declare(exchange=EXCHANGE, exchange_type="topic", durable=True)
        channel.basic_publish(
            exchange=EXCHANGE,
            routing_key=ROUTING_KEY,
            body=json.dumps(event).encode("utf-8"),
            properties=pika.BasicProperties(content_type="application/json", delivery_mode=2,
                                            message_id=event["eventId"], type="ClusteringCompleted"),
        )
        connection.close()
        log.info("Evenement ClusteringCompleted publie (run %s, demande %s)", result.runId, request_id)
    except Exception as exc:
        log.error("Echec de publication de ClusteringCompleted (run %s) : %s", result.runId, exc)