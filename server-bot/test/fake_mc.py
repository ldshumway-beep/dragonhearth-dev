# Fake Minecraft: game port 25599 accepts connections; RCON on 25598 answers "list" and "stop".
import socket, struct, threading, sys, time
players = {"n": 0}
stopped = threading.Event()
def game():
    s = socket.socket(); s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1); s.bind(("127.0.0.1", 25599)); s.listen(5); s.settimeout(0.5)
    while not stopped.is_set():
        try: c,_ = s.accept(); c.close()
        except socket.timeout: pass
    s.close()
def pkt(c, i, t, body):
    b = body.encode()
    c.sendall(struct.pack("<iii", len(b)+10, i, t) + b + b"\0\0")
def rcon():
    s = socket.socket(); s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1); s.bind(("127.0.0.1", 25598)); s.listen(5); s.settimeout(0.5)
    while not stopped.is_set():
        try: c,_ = s.accept()
        except socket.timeout: continue
        try:
            while True:
                h = c.recv(4)
                if not h: break
                n = struct.unpack("<i", h)[0]; d = b""
                while len(d) < n: d += c.recv(n-len(d))
                i, t = struct.unpack("<ii", d[:8]); body = d[8:-2].decode()
                if t == 3: pkt(c, i if body == "secret" else -1, 2, "")
                elif body == "list": pkt(c, i, 0, f"There are {players['n']} of a max of 6 players online: " + ("Alice" if players['n'] else ""))
                elif body == "stop": pkt(c, i, 0, "Stopping the server"); stopped.set()
                else: pkt(c, i, 0, "")
        except Exception as e: print("rcon err", e)
        c.close()
    s.close()
threading.Thread(target=game).start(); threading.Thread(target=rcon).start()
if len(sys.argv) > 1: players["n"] = int(sys.argv[1])
stopped.wait(); time.sleep(1); print("fake server stopped")
