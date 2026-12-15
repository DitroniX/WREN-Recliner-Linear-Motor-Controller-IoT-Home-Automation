"""Check that every image referenced by generated documentation can be decoded."""

from argparse import ArgumentParser
from collections import defaultdict
from concurrent.futures import ThreadPoolExecutor
from html.parser import HTMLParser
from io import BytesIO
from pathlib import Path
import sys
import time
from urllib.parse import quote, unquote, urljoin, urlsplit, urlunsplit
from urllib.request import Request, urlopen
from xml.etree import ElementTree

from PIL import Image, ImageSequence

ORIGIN = "https://ditronix.github.io"


class ImageReferences(HTMLParser):
    def __init__(self):
        super().__init__()
        self.urls = set()
        self.in_picture = False

    def handle_starttag(self, tag, attrs):
        attributes = dict(attrs)
        if tag == "picture":
            self.in_picture = True
        if tag == "img" and attributes.get("src"):
            self.urls.add(attributes["src"])
        if (tag == "img" or (tag == "source" and self.in_picture)) and attributes.get("srcset"):
            for candidate in attributes["srcset"].split(","):
                if fields := candidate.split():
                    self.urls.add(fields[0])

    def handle_endtag(self, tag):
        if tag == "picture":
            self.in_picture = False


def decode_image(data, is_svg):
    if is_svg:
        if ElementTree.fromstring(data).tag.split("}")[-1] != "svg":
            raise ValueError("Expected an SVG image")
        return
    with Image.open(BytesIO(data)) as image:
        image.verify()
    with Image.open(BytesIO(data)) as image:
        for frame in ImageSequence.Iterator(image):
            frame.load()


def check_image(site, url, local_path):
    parsed = urlsplit(url)
    is_svg = parsed.path.lower().endswith(".svg")
    try:
        if local_path is not None:
            file = (site / unquote(local_path)).resolve()
            if not file.is_relative_to(site):
                raise ValueError("Image path points outside the built site")
            decode_image(file.read_bytes(), is_svg)
        elif parsed.scheme in {"https", "http"}:
            for attempt in range(3):
                try:
                    request = Request(url, headers={"User-Agent": "DitroniX documentation image check"})
                    with urlopen(request, timeout=15) as response:
                        decode_image(
                            response.read(),
                            is_svg or response.headers.get_content_type() == "image/svg+xml",
                        )
                    break
                except OSError:
                    if attempt == 2:
                        raise
                    time.sleep(attempt + 1)
        else:
            raise ValueError("Unsupported image URL")
    except (OSError, ValueError, ElementTree.ParseError, SyntaxError) as error:
        if isinstance(error, Image.UnidentifiedImageError):
            return "The response is not a decodable image"
        return str(error)
    return None


def main(site, site_url, external_prefixes):
    base = urlsplit(site_url)
    if not site_url.endswith("/"):
        raise SystemExit("The site URL must end in a slash")

    def local_path(url):
        parsed = urlsplit(url)
        if parsed.netloc == base.netloc and parsed.path.startswith(base.path):
            if not parsed.path.startswith(tuple(external_prefixes)):
                return parsed.path[len(base.path):]
        return None

    references = defaultdict(set)
    pages = sorted(site.rglob("*.html"))
    if not pages:
        raise SystemExit(f"No generated documentation pages found in {site}")

    for file in pages:
        relative = file.relative_to(site).as_posix()
        parser = ImageReferences()
        parser.feed(file.read_text(encoding="utf-8"))
        for reference in parser.urls:
            url = urlsplit(urljoin(site_url + quote(relative), reference))
            references[urlunsplit(url._replace(fragment=""))].add(relative)

    if not references:
        raise SystemExit("No image references found in the generated documentation")

    urls = sorted(references)
    local = sum(local_path(url) is not None for url in urls)
    with ThreadPoolExecutor(max_workers=12) as executor:
        results = executor.map(lambda url: check_image(site, url, local_path(url)), urls)
        failures = [(url, error) for url, error in zip(urls, results) if error]

    for url, error in failures:
        print(f"Broken image: {url} ({error})", file=sys.stderr)
        for page in sorted(references[url]):
            print(f"  Referenced by {page}", file=sys.stderr)
    print(f"Checked {local} local and {len(urls) - local} remote images across {len(pages)} HTML pages.")
    return int(bool(failures))


if __name__ == "__main__":
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("site", type=Path)
    parser.add_argument("--site-url", default=ORIGIN + "/")
    parser.add_argument("--external-prefix", action="append", default=[])
    args = parser.parse_args()
    raise SystemExit(main(args.site.resolve(), args.site_url, args.external_prefix))
