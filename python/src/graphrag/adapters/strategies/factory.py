"""Chooses the model strategy served by /v1/predict."""

from graphrag.adapters.strategies.baseline import BaselineStrategy
from graphrag.domain.ports import ModelStrategy


def build_strategy() -> ModelStrategy:
    return BaselineStrategy()
