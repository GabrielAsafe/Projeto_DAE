# Diagramas formatados para VS Code

Este pacote contém os **3 documentos Markdown corrigidos**, **6 diagramas Mermaid editáveis** e as respetivas imagens **SVG e PNG**.

## Como ver no VS Code

1. Abra esta pasta no VS Code.
2. Abra `api.md`, `diagrama.md` ou `divisão.md`.
3. Prima `Ctrl+Shift+V` (Windows/Linux) ou `Cmd+Shift+V` (macOS) para abrir a pré-visualização Markdown.
4. As imagens SVG estão incorporadas nos documentos, por isso são visíveis mesmo sem suporte Mermaid.
5. Para visualizar **e editar diretamente os blocos `mermaid`** na pré-visualização, instale a extensão **Markdown Preview Mermaid Support** se a sua versão do VS Code não os apresentar automaticamente.

## Ficheiros

- `api.md`: arquitetura de comunicação REST.
- `diagrama.md`: UML frontend, domínio, serviços do backend e sequência.
- `divisão.md`: divisão do trabalho e dependências.
- `mermaid/*.mmd`: fonte Mermaid independente de cada diagrama.
- `imagens/*.svg`: vetoriais escaláveis, ideais para relatórios e zoom.
- `imagens/*.png`: imagens prontas a inserir em documentos/apresentações.

**Nota:** os ficheiros originais continham CSS e rótulos de uma renderização anterior, não o código Mermaid. Por isso, os seis diagramas foram reconstruídos a partir das entidades, métodos, regras e descrições presentes nos documentos. As imagens SVG/PNG foram desenhadas como representações equivalentes, preservando a estrutura dos diagramas.
