from fastapi.testclient import TestClient
from pydantic import SecretStr

from graphrag.adapters.api.app import create_app
from graphrag.config import Settings
from graphrag.graph.corpus import CORPUS
from graphrag.graph.query import GraphRag, compare
from graphrag.graph.store import Graph, PatternExtractor

TOKEN = "n" * 40


def engine() -> GraphRag:
    return GraphRag(Graph.build(CORPUS), CORPUS)


def test_extraction() -> None:
    triples = PatternExtractor().extract("Ayesha Rahman is the CEO of Indus Digital Bank.")
    assert triples == [("Ayesha Rahman", "Person", "CEO_OF", "Indus Digital Bank", "Organization")]
    graph = Graph.build(CORPUS)
    assert graph.nodes["Lahore"] == "Place"
    assert len(graph.edges) == len(CORPUS)


def test_multi_hop_path_with_evidence() -> None:
    answer = engine().ask("How is Ayesha Rahman connected to QuickPay Wallet?")
    assert answer.strategy == "multi_hop"
    assert "3-hop" in answer.text and "acquired" in answer.text
    assert len(answer.evidence) == 3


def test_local_global_and_fallback() -> None:
    rag = engine()
    local = rag.ask("Where is Cloudnine Systems headquartered?")
    assert local.strategy == "local" and "Dubai" in local.text
    assert rag.ask("Give me an overview of the ecosystem").strategy == "global"
    fallback = rag.ask("Which company handles farmer loans?")
    assert fallback.strategy == "plain_rag" and "Kisan" in fallback.text
    assert rag.ask("zzz qqq").text == "I don't know."
    assert Graph.build(CORPUS).shortest_path("Lahore", "Nowhere") is None


def test_communities_cover_all_nodes() -> None:
    graph = Graph.build(CORPUS)
    groups = graph.communities()
    assert sum(len(v) for v in groups.values()) == len(graph.nodes)
    assert len(groups) >= 2


def test_graph_beats_plain_rag_on_multi_hop() -> None:
    report = compare(engine())
    assert report["graph_rag_accuracy"] == 1.0
    assert report["graph_rag_accuracy"] > report["plain_rag_accuracy"]


def test_api() -> None:
    client = TestClient(create_app(Settings(environment="test", service_token=SecretStr(TOKEN))))
    h = {"X-Service-Token": TOKEN}
    body = {"question": "How is Green Valley Ventures connected to Kisan Cooperative?"}
    assert client.post("/v1/graph/ask", json=body, headers=h).json()["strategy"] == "multi_hop"
    assert client.get("/v1/graph/comparison", headers=h).json()["graph_rag_accuracy"] == 1.0
