package net.spicule.morel

import com.vladsch.flexmark.ext.yaml.front.matter.AbstractYamlFrontMatterVisitor
import com.vladsch.flexmark.ext.yaml.front.matter.YamlFrontMatterExtension
import com.vladsch.flexmark.html.HtmlRenderer
import com.vladsch.flexmark.parser.Parser
import com.vladsch.flexmark.util.data.MutableDataSet
import java.nio.file.Files
import java.nio.file.Paths

data class Recipe(val slug: String, val title: String, val description: String)

fun main() {
    val root = Paths.get("").toAbsolutePath()
    val recipesDir = root.resolve("recipes")
    val publicDir = root.resolve("public")
    Files.createDirectories(publicDir)

    val options = MutableDataSet().apply {
        set(Parser.EXTENSIONS, listOf(YamlFrontMatterExtension.create()))
    }
    val parser = Parser.builder(options).build()
    val renderer = HtmlRenderer.builder(options).build()

    val index = mutableListOf<Recipe>()

    Files.list(recipesDir).use { stream ->
        stream
            .filter { it.fileName.toString().matches(Regex("\\d{2}-.+\\.md")) }
            .sorted()
            .forEach { path ->
                val source = Files.readString(path)
                val doc = parser.parse(source)
                val visitor = AbstractYamlFrontMatterVisitor()
                visitor.visit(doc)
                val fm = visitor.data
                val title = fm["title"]?.firstOrNull() ?: path.fileName.toString()
                val description = fm["description"]?.firstOrNull() ?: ""
                val body = renderer.render(doc)
                val slug = path.fileName.toString().removeSuffix(".md")
                Files.writeString(
                    publicDir.resolve("$slug.html"),
                    pageTemplate(title, description, body)
                )
                index.add(Recipe(slug, title, description))
                println("wrote $slug.html")
            }
    }

    Files.writeString(publicDir.resolve("index.html"), indexTemplate(index))
    Files.writeString(publicDir.resolve("playground.js"), playgroundJs())
    Files.writeString(publicDir.resolve("style.css"), styleCss())
    println("done — ${index.size} recipes + index + assets in $publicDir")
}

private fun pageTemplate(title: String, description: String, body: String): String =
    """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>${title.escape()} — Morel Cookbook</title>
<meta name="description" content="${description.escape()}">
<link rel="stylesheet" href="style.css">
</head>
<body>
<header><a href="index.html">Morel Cookbook</a></header>
<main>
$body
</main>
<script src="playground.js"></script>
</body>
</html>
"""

private fun indexTemplate(recipes: List<Recipe>): String {
    val lis = recipes.joinToString("\n") {
        """  <li><a href="${it.slug}.html">${it.title.escape()}</a> — ${it.description.escape()}</li>"""
    }
    return """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>Morel Cookbook</title>
<link rel="stylesheet" href="style.css">
</head>
<body>
<header><strong>Morel Cookbook</strong></header>
<main>
<h1>Recipes</h1>
<ul>
$lis
</ul>
</main>
</body>
</html>
"""
}

private fun String.escape(): String =
    replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

private fun playgroundJs(): String = """
(function () {
  var blocks = Array.prototype.slice.call(
    document.querySelectorAll('pre > code.language-morel')
  );

  blocks.forEach(function (code, idx) {
    var pre = code.parentElement;
    var btn = document.createElement('button');
    btn.textContent = 'Run';
    btn.className = 'run';
    var out = document.createElement('pre');
    out.className = 'playground-output';
    out.hidden = true;

    btn.addEventListener('click', async function () {
      btn.disabled = true;
      btn.textContent = 'Running…';
      out.hidden = false;
      out.textContent = '';

      // Each /run spawns a fresh JVM. Send every prior Morel block as setup
      // (so `val` bindings from the main example are in scope), separated
      // from the clicked block by a marker comment that Morel echoes back
      // verbatim. We then show only the output that follows the marker —
      // the reader sees the result of the block they actually clicked.
      var marker = '(* >>>CLICKED<<< *)';
      var setup = [];
      for (var i = 0; i < idx; i++) {
        setup.push(blocks[i].textContent.trim());
      }
      var source =
        (setup.length ? setup.join('\n\n') + '\n\n' : '') +
        marker + '\n\n' +
        blocks[idx].textContent.trim() + '\n';

      try {
        var res = await fetch('/run', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ source: source })
        });
        var body = await res.json();
        var text = body.output || body.error || '(no output)';
        var cut = text.indexOf(marker);
        if (cut >= 0) {
          text = text.slice(cut + marker.length).replace(/^\s+/, '');
        }
        out.textContent = text;
      } catch (e) {
        out.textContent = 'Request failed: ' + e.message;
      } finally {
        btn.disabled = false;
        btn.textContent = 'Run';
      }
    });

    pre.parentNode.insertBefore(btn, pre.nextSibling);
    pre.parentNode.insertBefore(out, btn.nextSibling);
  });
})();
"""

private fun styleCss(): String = """
:root { --ink: #222; --bg: #fefcf8; --accent: #6b4e2e; --mute: #666; }
* { box-sizing: border-box; }
body { margin: 0; font: 16px/1.55 Georgia, serif; color: var(--ink); background: var(--bg); }
header { padding: 1rem 1.5rem; border-bottom: 1px solid #ddd; }
header a, header strong { color: var(--accent); text-decoration: none; font-weight: 700; }
main { max-width: 42rem; padding: 1.5rem; margin: 0 auto; }
h1, h2, h3 { font-family: Georgia, serif; }
pre { background: #f1ece2; padding: 0.75rem 1rem; overflow-x: auto; border-left: 3px solid var(--accent); }
code { font: 14px/1.5 "SF Mono", Menlo, monospace; }
pre code { font-size: 14px; }
button.run { margin: 0.25rem 0 0.5rem; padding: 0.3rem 0.8rem; background: var(--accent); color: #fff; border: 0; cursor: pointer; font: inherit; }
button.run:disabled { opacity: 0.6; cursor: wait; }
.playground-output { background: #222; color: #eee; border-left-color: #999; }
a { color: var(--accent); }
ul { padding-left: 1.25rem; }
li { margin-bottom: 0.25rem; }
"""
