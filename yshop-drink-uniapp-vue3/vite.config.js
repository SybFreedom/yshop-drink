import fs from 'node:fs'
import path from 'node:path'
import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

function copyStaticDir() {
  return {
    name: 'copy-static-dir',
    closeBundle() {
      const inputDir = process.env.UNI_INPUT_DIR || process.cwd()
      const outputDir = process.env.UNI_OUTPUT_DIR
      if (!outputDir) {
        return
      }

      const sourceDir = path.resolve(inputDir, 'static')
      const targetDir = path.resolve(outputDir, 'static')
      if (!fs.existsSync(sourceDir)) {
        return
      }

      fs.mkdirSync(targetDir, { recursive: true })
      fs.cpSync(sourceDir, targetDir, { recursive: true })
    },
  }
}

export default defineConfig({
  plugins: [uni(), copyStaticDir()],
})
