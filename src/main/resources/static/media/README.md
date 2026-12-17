# Local demo media

Place local demo files in the matching directory. Spring serves this tree as `/media/...`:

- `avatars/` — user profile pictures
- `news/` — publication images
- `events/` — event covers
- `attachments/` — chat attachment examples

The sample rows in `db/seed/seed.sql` refer to filenames that can be placed here. These directories are for local development; production uploads should use persistent object storage.
