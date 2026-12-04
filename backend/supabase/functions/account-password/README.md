Deploy as account-password with platform verify_jwt disabled; the handler explicitly
validates every bearer token with auth.getUser and checks the live profile role/status.
Never remove these checks. No service key is sent to the Android app.
The quick-handler legacy create route delegates to this function.
