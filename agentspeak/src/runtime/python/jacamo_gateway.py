# Copied by the IDK (AgentSpeak profile) into every JaCaMo project with Python
# code, and rewritten every time the code is generated: do not edit it.
"""Runs a Python module of the JaCaMo project for its Java gateway.

The artifacts and internal actions implemented in Python (generated classes
that use pygateway.PythonGateway) start this program with the path of their
module. It loads the module, says which functions it has and then runs the
calls it receives, one JSON line each:

    Java   -> Python   {"call": "inc", "args": [1, "a"]}
    Python -> Java     {"ok": true, "result": 2, "events": [...]}
                       {"ok": false, "error": "ZeroDivisionError: ..."}

What the module prints goes to the console of the application (standard
error): the standard output is only for the answers.
"""

import importlib.util
import json
import os
import sys
import traceback

import jacamo_api

_answers = sys.stdout


def _send(message):
    _answers.write(json.dumps(message, default=str) + "\n")
    _answers.flush()


def _load(path):
    name = os.path.splitext(os.path.basename(path))[0]
    spec = importlib.util.spec_from_file_location(name, path)
    module = importlib.util.module_from_spec(spec)
    sys.modules[name] = module
    spec.loader.exec_module(module)
    return module


def _functions(module):
    return sorted(n for n, f in vars(module).items() if callable(f) and not n.startswith("_")
                  and not isinstance(f, type) and n != "jacamo_api")


def main():
    path = os.path.abspath(sys.argv[1])
    sys.stdout = sys.stderr  # print() of the module goes to the console
    sys.path.insert(0, os.path.dirname(path))
    try:
        module = _load(path)
    except Exception as e:  # the module has an error: say it to the gateway
        traceback.print_exc()
        _send({"ok": False, "error": "%s: %s" % (type(e).__name__, e)})
        return
    _send({"ok": True, "functions": _functions(module)})
    for line in sys.stdin:
        if not line.strip():
            continue
        del jacamo_api._events[:]
        try:
            request = json.loads(line)
            name = request.get("call", "")
            function = getattr(module, name, None)
            if name.startswith("_") or not callable(function):
                raise NameError("%s has no function %s" % (os.path.basename(path), name))
            result = function(*request.get("args", []))
            _send({"ok": True, "result": result, "events": list(jacamo_api._events)})
        except Exception as e:
            traceback.print_exc()
            _send({"ok": False, "error": "%s: %s" % (type(e).__name__, e), "events": list(jacamo_api._events)})


if __name__ == "__main__":
    main()
