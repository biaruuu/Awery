# Streaming sources

Awery can use an [Anivexa API](https://github.com/walterwhite-69/Anivexa-API) server as a source of
episodes. Awery doesn't ship, host or recommend any server. You are responsible for using only
content which you are allowed to access in your country.

## Add a server

1. Run a server (see the Anivexa API readme):
   ```
   git clone https://github.com/walterwhite-69/Anivexa-API
   cd Anivexa-API
   npm install
   node server.js
   ```
2. In Awery open **Settings → Streaming sources → Add server** and enter its address,
   for example `192.168.1.5:4000` for a computer in the same network.
3. Open an anime from the AniList catalog, then **Watch → server → provider → Subbed/Dubbed → episode → source**.

## Good to know

- Streaming servers work only with titles from the AniList catalog.
- A provider shows the title it has matched next to its name. Check it if something looks wrong,
  since the matching itself happens on the server.
- Providers depend on third party websites and some of them may fail. Try another one.
- Sources marked "Web player" open in the built-in browser.
