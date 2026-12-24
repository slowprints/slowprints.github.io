// Turn the links stored in the instagram / youtube tables into embeddable iframe URLs.
// Anything that isn't a recognisable post/video link returns null and is skipped.

function parse(link: string): URL | null {
  try {
    const url = new URL(link.trim());
    return url.protocol === "https:" || url.protocol === "http:" ? url : null;
  } catch {
    return null;
  }
}

const hostIs = (url: URL, domain: string) => url.hostname === domain || url.hostname.endsWith(`.${domain}`);

export type YoutubeEmbed = { src: string; vertical: boolean; watchUrl: string };

// youtube.com/watch?v=ID, youtu.be/ID, youtube.com/shorts/ID, /embed/ID, /live/ID
export function youtubeEmbed(link: string): YoutubeEmbed | null {
  const url = parse(link);
  if (!url) return null;
  let id: string | null = null;
  let vertical = false;
  if (hostIs(url, "youtu.be")) {
    id = url.pathname.split("/")[1] ?? null;
  } else if (hostIs(url, "youtube.com")) {
    const [, kind, value] = url.pathname.split("/");
    if (kind === "watch") id = url.searchParams.get("v");
    else if (kind === "shorts" || kind === "embed" || kind === "live") id = value ?? null;
    vertical = kind === "shorts";
  }
  if (!id || !/^[A-Za-z0-9_-]{11}$/.test(id)) return null;
  return {
    src: `https://www.youtube-nocookie.com/embed/${id}`,
    vertical,
    watchUrl: `https://www.youtube.com/watch?v=${id}`,
  };
}

export type InstagramEmbed = { src: string; postUrl: string };

// instagram.com/p/CODE, /reel/CODE, /reels/CODE, /tv/CODE (also with a username in front)
export function instagramEmbed(link: string): InstagramEmbed | null {
  const url = parse(link);
  if (!url || !hostIs(url, "instagram.com")) return null;
  const match = url.pathname.match(/\/(p|reels?|tv)\/([A-Za-z0-9_-]+)/);
  if (!match) return null;
  const kind = match[1] === "reels" ? "reel" : match[1];
  const postUrl = `https://www.instagram.com/${kind}/${match[2]}/`;
  return { src: `${postUrl}embed/`, postUrl };
}
