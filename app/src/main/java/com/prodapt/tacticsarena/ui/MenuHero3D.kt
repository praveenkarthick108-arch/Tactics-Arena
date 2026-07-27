package com.prodapt.tacticsarena.ui

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * A live, procedurally-generated 3D scene (Three.js in a WebView) used as the
 * main-menu centerpiece: rotating glowing crystals, orbiting point lights and a
 * starfield. Needs NO model files — real 3D that works out of the box.
 * (Loads the open-source Three.js library from a CDN; requires INTERNET.)
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MenuHero3D(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                setBackgroundColor(android.graphics.Color.parseColor("#0B1020"))
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                loadDataWithBaseURL(null, HERO_HTML, "text/html", "utf-8", null)
            }
        },
        onRelease = { it.destroy() }
    )
}

// Self-contained Three.js scene. No '$' characters are used (Kotlin string interpolation).
private const val HERO_HTML = """
<!doctype html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no">
<style>
  html,body{margin:0;padding:0;height:100%;overflow:hidden;background:#0B1020;}
  canvas{display:block;}
</style>
<script src="https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js"></script>
</head>
<body>
<script>
  var scene, camera, renderer, group, lights = [], stars;
  function init() {
    scene = new THREE.Scene();
    camera = new THREE.PerspectiveCamera(55, window.innerWidth / window.innerHeight, 0.1, 100);
    camera.position.set(0, 0, 8);

    renderer = new THREE.WebGLRenderer({ antialias: true, alpha: false });
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
    renderer.setSize(window.innerWidth, window.innerHeight);
    renderer.setClearColor(0x0B1020, 1);
    document.body.appendChild(renderer.domElement);

    group = new THREE.Group();
    scene.add(group);

    var colors = [0x5B8DEF, 0xFFC94D, 0x8E7BEF, 0x4FBFA8];
    for (var i = 0; i < 5; i++) {
      var geo = new THREE.OctahedronGeometry(0.8 + Math.random() * 0.5, 0);
      var mat = new THREE.MeshStandardMaterial({
        color: colors[i % colors.length],
        emissive: colors[i % colors.length],
        emissiveIntensity: 0.35,
        metalness: 0.6,
        roughness: 0.25,
        flatShading: true
      });
      var mesh = new THREE.Mesh(geo, mat);
      var ang = (i / 5) * Math.PI * 2;
      mesh.position.set(Math.cos(ang) * 2.6, Math.sin(ang) * 1.3, Math.sin(ang) * 1.2);
      mesh.userData.spin = 0.3 + Math.random() * 0.6;
      group.add(mesh);

      var wireMat = new THREE.MeshBasicMaterial({ color: colors[i % colors.length], wireframe: true, transparent: true, opacity: 0.25 });
      var wire = new THREE.Mesh(geo.clone(), wireMat);
      wire.scale.setScalar(1.15);
      mesh.add(wire);
    }

    // Central crown-like core
    var coreMat = new THREE.MeshStandardMaterial({ color: 0xFFD479, emissive: 0xFFC94D, emissiveIntensity: 0.6, metalness: 0.8, roughness: 0.2, flatShading: true });
    var core = new THREE.Mesh(new THREE.IcosahedronGeometry(1.0, 0), coreMat);
    group.add(core);

    scene.add(new THREE.AmbientLight(0x334466, 1.0));
    var lc = [0x5B8DEF, 0xFFC94D, 0xE0533A];
    for (var j = 0; j < 3; j++) {
      var pl = new THREE.PointLight(lc[j], 0.9, 30);
      lights.push(pl);
      scene.add(pl);
    }

    // Starfield
    var starGeo = new THREE.BufferGeometry();
    var positions = [];
    for (var s = 0; s < 400; s++) {
      positions.push((Math.random() - 0.5) * 40, (Math.random() - 0.5) * 30, (Math.random() - 0.5) * 30 - 5);
    }
    starGeo.setAttribute('position', new THREE.Float32BufferAttribute(positions, 3));
    var starMat = new THREE.PointsMaterial({ color: 0x9AA4B8, size: 0.06, transparent: true, opacity: 0.7 });
    stars = new THREE.Points(starGeo, starMat);
    scene.add(stars);

    window.addEventListener('resize', onResize);
    animate();
  }

  function onResize() {
    camera.aspect = window.innerWidth / window.innerHeight;
    camera.updateProjectionMatrix();
    renderer.setSize(window.innerWidth, window.innerHeight);
  }

  function animate() {
    requestAnimationFrame(animate);
    var t = Date.now() * 0.001;
    group.rotation.y = t * 0.35;
    group.rotation.x = Math.sin(t * 0.4) * 0.15;
    for (var i = 0; i < group.children.length; i++) {
      var c = group.children[i];
      if (c.userData && c.userData.spin) { c.rotation.x += 0.01 * c.userData.spin; c.rotation.y += 0.012 * c.userData.spin; }
    }
    for (var j = 0; j < lights.length; j++) {
      var a = t * (0.6 + j * 0.3) + j * 2.1;
      lights[j].position.set(Math.cos(a) * 5, Math.sin(a * 0.8) * 4, Math.sin(a) * 5 + 2);
    }
    if (stars) stars.rotation.y = t * 0.02;
    renderer.render(scene, camera);
  }

  if (window.THREE) { init(); } else { window.addEventListener('load', function(){ if (window.THREE) init(); }); }
</script>
</body>
</html>
"""
