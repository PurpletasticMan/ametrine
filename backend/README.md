# Galaxy Client backend (Supabase)

1. Make a free project at supabase.com.
2. Open the SQL editor, paste `schema.sql` and run it.
3. Project Settings > API: copy the **Project URL** and the **anon / publishable key** into `Backend.java`
   (`src/main/java/com/purpletasticman/galaxyclient/Backend.java`).
   Never put the `service_role` key anywhere in the mod or the repo.
4. Add and edit store items in the Table Editor (`store_items`). Only your Supabase login can change them.
5. Manage codes in the SQL editor with `add_code`, `remove_code` and the select at the bottom of `schema.sql`.

Codes are saved hashed, so the table never contains the codes themselves. Keep your own list of what you handed out.

Buying and redeeming (which need the player's Minecraft account checked) come in a later update.
