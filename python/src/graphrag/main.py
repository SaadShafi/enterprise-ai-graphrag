"""ASGI entry point: `uvicorn graphrag.main:app`."""

from graphrag.adapters.api.app import create_app

app = create_app()
