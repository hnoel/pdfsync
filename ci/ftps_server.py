# SPDX-License-Identifier: GPL-3.0-or-later
from pyftpdlib.authorizers import DummyAuthorizer
from pyftpdlib.handlers import TLS_FTPHandler
from pyftpdlib.servers import FTPServer

auth = DummyAuthorizer()
auth.add_user("test", "test", "ci/root", perm="elr")
h = TLS_FTPHandler
h.certfile, h.keyfile, h.authorizer = "ci/cert.pem", "ci/key.pem", auth
h.tls_control_required = h.tls_data_required = True
h.masquerade_address = "10.0.2.2"
h.passive_ports = range(30000, 30010)
FTPServer(("0.0.0.0", 2121), h).serve_forever()
