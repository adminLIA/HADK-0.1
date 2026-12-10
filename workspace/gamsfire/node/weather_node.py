"""GAMS-Fire (HADK): the node of the regional weather service, an MCP server
that is the environment of another node (MCPServer WeatherNode, Location
remote). The intelligence ScanAdvisor of the UAV coordinator may ask it for
the weather at a landmark (getWeather) while it proposes the next scan; the
coordinator runs the call (harness.remote). It needs the official MCP SDK for
Python, 2.x:

    python -m venv venv && venv/bin/pip install mcp
    venv/bin/python node/weather_node.py          http://127.0.0.1:8770/mcp

Without the node the example runs the same: the call fails and the advisor
proposes the target of the ranking.
"""
import sys

from mcp.server.mcpserver import MCPServer

# the night of the scenario: a westerly wind pushes the fire from Aldea to Vilar
WEATHER = {
    "Aldea": "wind from the west, 30 km/h, gusts 45 km/h, towards Vilar; humidity 18%",
    "Vilar": "wind from the west, 25 km/h; humidity 22%",
    "Monte": "calm, wind from the south-west 5 km/h; humidity 41%",
}

node = MCPServer("gamsfire-weather", instructions="The weather of the regional weather service.")


@node.tool()
def getWeather(landmark: str) -> str:
    """The wind and the humidity at a landmark."""
    w = WEATHER.get(landmark, "no station near " + landmark)
    print("weather node: getWeather", landmark, "->", w, file=sys.stderr, flush=True)
    return w


if __name__ == "__main__":
    node.run(transport="streamable-http", host="127.0.0.1",
             port=int(sys.argv[1]) if len(sys.argv) > 1 else 8770)
