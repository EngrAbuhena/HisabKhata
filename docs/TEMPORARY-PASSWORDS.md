# Temporary passwords — v1.7.1

## Superadmin
- Create User in Admin Dashboard: enter email, temporary password (8–128 characters),
  name and role. Only Superadmin can create accounts or reset passwords.
- For recovery, choose Reset password on a non-Superadmin account. Enter another
  temporary password and share it with the user through a trusted private channel.
- The app does not email passwords or retain them for later display.
- Superadmin self-recovery is intentionally excluded; recover the owner through
  trusted Supabase administration rather than another app user.

## User
- Sign in with the email and temporary password.
- Enter the temporary password again, a different new password and confirmation.
- Until this succeeds, the main app and cloud sync remain gated.
- Password fields are in-memory only and not saved across process death.
- Remember Me restoration also checks the live server flag before opening the app.
- Existing sessions recheck on foreground and sync. Server data policies check the
  live auth metadata, so stale JWT claims cannot bypass the password-required flag.
- This cannot remotely erase data already cached on an offline device. Password
  reset is not a remote wipe, and old versions may still display offline cache.

## Deployment
The connected Supabase project has account-password deployed and the four password
readiness migrations applied. The legacy quick-handler now delegates creation to
the same Superadmin-only endpoint. Source is included for reproducibility.
On another project apply migrations in order and deploy account-password and the
legacy handler if needed. Platform JWT verification is disabled for these routes
because each request is explicitly verified with Auth getUser in account-password.
Never remove that authentication check or expose the service-role key in Android.

## Manual acceptance test (use a disposable account)
1. Superadmin creates user. Normal Admin must not be able to create/reset users.
2. Sign in as user: password screen appears before any app content or sync.
3. Wrong temporary password, same new password and mismatched confirmation fail.
4. Different matching new password succeeds and opens the app; sign out/in with it.
5. Superadmin resets user; old password fails and new temporary password prompts again.
6. Restart while password change is pending, with Remember Me on and off.
7. Verify recovery while device has a prior session and pending offline changes.
8. Test network failure during password change: no successful UI until server confirms.

Automatic cloud-data gates are deployed. End-to-end Android/device acceptance is
still required before publishing to production.
