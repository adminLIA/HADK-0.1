"""HADK: the environment of another node, a small MCP server for trying the
remote MCPServer of the harness (see HADK-metamodel.md). It needs the
official MCP SDK for Python, 2.x (pip install mcp).

    python citynode.py 8765     streamable HTTP at http://127.0.0.1:8765/mcp
    python citynode.py stdio    standard input and output
"""
import sys

from mcp.server.mcpserver import MCPServer

SPOTS = {"north": 12, "south": 3}
mcp = MCPServer("citynode")


@mcp.tool()
def freeSpots(zone: str) -> int:
    """Free spots of a zone of the city."""
    print("citynode: freeSpots", zone, file=sys.stderr, flush=True)
    return SPOTS.get(zone, 0)


@mcp.tool()
def closeZone(zone: str) -> str:
    """Closes a zone of the city (irreversible): the model does not expose it."""
    print("citynode: closeZone", zone, file=sys.stderr, flush=True)
    return "zone " + zone + " closed"


if __name__ == "__main__":
    if len(sys.argv) > 1 and sys.argv[1] == "stdio":
        mcp.run()
    else:
        mcp.run(transport="streamable-http", host="127.0.0.1",
                port=int(sys.argv[1]) if len(sys.argv) > 1 else 8765)
